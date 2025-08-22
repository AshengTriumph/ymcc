package cn.cgs.ymcc.service.impl;

import cn.cgs.ymcc.api.MediaFeignAPI;
import cn.cgs.ymcc.api.SearchFeignAPI;
import cn.cgs.ymcc.constants.BusinessConstants;
import cn.cgs.ymcc.doc.CourseDoc;
import cn.cgs.ymcc.domain.*;
import cn.cgs.ymcc.dto.*;
import cn.cgs.ymcc.mapper.CourseMapper;
import cn.cgs.ymcc.result.JSONResult;
import cn.cgs.ymcc.service.*;
import cn.cgs.ymcc.vo.CourseDetailDataVo;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import jdk.nashorn.internal.scripts.JS;
import lombok.extern.log4j.Log4j;
import lombok.extern.slf4j.Slf4j;
import netscape.javascript.JSObject;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.locks.AbstractQueuedSynchronizer;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author whale
 * @since 2025-08-12
 */
@Service
@Slf4j
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements ICourseService {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Autowired
    private ITeacherService teacherService;

    @Autowired
    private ICourseDetailService courseDetailService;

    @Autowired
    private ICourseMarketService courseMarketService;

    @Autowired
    private ICourseResourceService courseResourceService;

    @Autowired
    private ICourseTeacherService courseTeacherService;

    @Autowired
    private ICourseSummaryService courseSummaryService;

    @Autowired
    private SearchFeignAPI searchFeignAPI;

    @Autowired
    private ICourseChapterService courseChapterService;

    @Autowired
    private MediaFeignAPI mediaFeignAPI;

    @Override
    public CourseInfoDto info(String courseIds) {
        //course
        //courseMarket
        String[] ids = courseIds.split(",");
        List<Course> courses = selectBatchIds(Arrays.asList(ids));
        List<CourseMarket> courseMarkets = courseMarketService.selectBatchIds(Arrays.asList(ids));

        BigDecimal totalAmount = new BigDecimal(0);
        List<CourseDto> courseDtos = new ArrayList<>();
        for (CourseMarket courseMarket:
             courseMarkets) {
            totalAmount = totalAmount.add(courseMarket.getPrice());
            for (Course course:
                 courses) {
                if (courseMarket.getId().longValue()==course.getId().longValue()){
                    CourseDto courseDto = new CourseDto(course,courseMarket);
                    courseDtos.add(courseDto);
                }
            }
        }
        CourseInfoDto courseInfoDto = new CourseInfoDto();
        courseInfoDto.setCourseInfos(courseDtos);
        courseInfoDto.setTotalAmount(totalAmount);

        return courseInfoDto;
    }

    @Override
    public CourseDetailDataVo detail(Long courseId) {
        //课程 Course
        Course course = selectById(courseId);
        //课程收费 CourseMarket
        CourseMarket courseMarket = courseMarketService.selectById(courseId);

        //课程对应章节 List<CourseChapter>
        Wrapper<CourseChapter> ww= new EntityWrapper<>();
        ww.eq("course_id",courseId);
        List<CourseChapter> courseChapters = courseChapterService.selectList(ww);

        //远程调用媒资服务，根据id查询MediaFile
        JSONResult jsonResult = mediaFeignAPI.selectMediaFileByCourseId(courseId);
        Object data = jsonResult.getData();
        String jsonString = JSONObject.toJSONString( data);
        List<MediaFile> mediaFiles = JSONObject.parseArray(jsonString, MediaFile.class);

        mediaFiles.forEach(mediaFile -> {
            courseChapters.forEach(courseChapter -> {
                if (mediaFile.getChapterId().longValue()==courseChapter.getId().longValue()){
                    courseChapter.getMediaFiles().add(mediaFile);
                }
            });
        });

        //课程讲师 Teacher
        List<Teacher> teachers = courseTeacherService.selectTeacherByCourseId(courseId);

        //课程详情 CourseDetail
        CourseDetail courseDetail = courseDetailService.selectById(courseId);

        //课程简介 CourseSummary
        CourseSummary courseSummary = courseSummaryService.selectById(courseId);

        CourseDetailDataVo courseDetailDataVo = new CourseDetailDataVo();
        courseDetailDataVo.setCourse(course);
        courseDetailDataVo.setCourseDetail(courseDetail);
        courseDetailDataVo.setCourseMarket(courseMarket);
        courseDetailDataVo.setCourseSummary(courseSummary);
        courseDetailDataVo.setCourseChapters(courseChapters);
        courseDetailDataVo.setTeachers(teachers);
        return courseDetailDataVo;
    }

    @Override
    @Transactional   // 开启本地事务-> 只操作一个数据库中的表，所以不需要考虑分布式事务
    public void save(CourseSaveDto courseSaveDto) {
        //1.校验  非空校验

        List<Long> teacherIds = courseSaveDto.getTeacherIds();
        //通过tid查询teacher 的信息
        List<Teacher> teachers = teacherService.selectBatchIds(teacherIds);
        //查询teach的 name，拼接成字符串
        String teachersName = teachers.stream().map(Teacher::getName).collect(Collectors.joining(","));
        //2.保存
        //course
        Course course = courseSaveDto.getCourse();
        course.setStatus(Course.STATUS_OFFLINE);
        course.setTeacherNames(teachersName);
        insert( course);

        //courseDetail
        CourseDetail courseDetail = courseSaveDto.getCourseDetail();
        courseDetail.setId(course.getId());
        courseDetailService.insert( courseDetail);

        //courseMarket
        CourseMarket courseMarket = courseSaveDto.getCourseMarket();
        courseMarket.setId(course.getId());
        courseMarketService.insert( courseMarket);

        //courseResource
        CourseResource courseResource = courseSaveDto.getCourseResource();
        courseResource.setCourseId(course.getId());
        courseResourceService.insert( courseResource);

        //courseTeacher
        List<CourseTeacher> courseTeachers = teacherIds.stream().map(teacherId -> {
            CourseTeacher courseTeacher = new CourseTeacher();
            courseTeacher.setCourseId(course.getId());
            courseTeacher.setTeacherId(teacherId);
            return courseTeacher;
        }).collect(Collectors.toList());
        /*List<CourseTeacher> courseTeachers = new ArrayList<>();
        for (Long teacherId : teacherIds) {
            CourseTeacher courseTeacher = new CourseTeacher();
            courseTeacher.setCourseId(course.getId());
            courseTeacher.setTeacherId(teacherId);
            courseTeachers.add(courseTeacher);
        }*/
    }

    @Override
    public void onLineCourse(List<Long> courseIds) {
        //1.参数校验
        //2.课程是否已上线,操作还未上线的
        List<Course> courses = selectBatchIds(courseIds);
        //3.修改课程状态
        courses.forEach(course -> {
            if (course.getStatus().equals(Course.STATUS_OFFLINE) ){
                course.setStatus(Course.STATUS_ONLINE);
                course.setOnlineTime(new Date());
            }

        });
        updateBatchById(courses);
        //=======================================================

        List<CourseDoc> courseDocs = new ArrayList<>();
        courses.forEach(course -> {
            CourseDoc courseDoc = new CourseDoc();
            BeanUtils.copyProperties(course,courseDoc);
            //查询t_course_market
            CourseMarket courseMarket = courseMarketService.selectById(course.getId());
            BeanUtils.copyProperties(courseMarket,courseDoc);

            //查询t_course_summary
            CourseSummary courseSummary = courseSummaryService.selectById(course.getId());
            BeanUtils.copyProperties(courseSummary,courseDoc);

            courseDocs.add(courseDoc);

        });
        //准备一个list
        //4.调用搜索服务，添加到ES
        searchFeignAPI.save(courseDocs);


//        new Thread(this::publishMessage).start();
        publishMessage();


    }


    public void publishMessage() {
        // 5.消息推送->异步操作->MQ
        //发送消息 单向消息、同步消息、异步消息
        //消息的数据
        //消息推送：短信推送、邮件推送、站内消息推送

        //准备数据
        MessageStationDto messageStationDto = new MessageStationDto();
        messageStationDto.setTitle("课程上线通知");
        messageStationDto.setContent("尊敬的客户，Hadoop课程已上线，请查收......");
        messageStationDto.setType("系统消息");
        List<Long> userIds = Arrays.asList(1L, 2L, 3L, 4L, 5L);
        messageStationDto.setUserIds(userIds);
        //站内消息推送
        SendResult sendResultStation = rocketMQTemplate.syncSend(BusinessConstants.ROCKETMQ_COURSE_PUBLISH_MESSAGE_TOPIC +
                        ":" + BusinessConstants.ROCKETMQ_COURSE_PUBLISH_MESSAGE_TAGS_STATION,
                MessageBuilder.withPayload(JSONObject.toJSONString(messageStationDto)).build());
        log.info("站内消息发送成功：{}", sendResultStation);

        //短信消息推送
        MessageSmsDto messageSmsDto = new MessageSmsDto();
        messageSmsDto.setTitle("课程上线通知");
        messageSmsDto.setContent("尊敬的客户，Hadoop课程已上线，请查收......");
        //原则上应该远程调用user服务查询 目前使用假的数据
        List<UserPhoneIPDto> userPhoneIPDtos = Arrays.asList(
                new UserPhoneIPDto("127.0.0.1", 1L, "13888888888"),
                new UserPhoneIPDto("127.0.0.1", 2L, "13888888888"),
                new UserPhoneIPDto("127.0.0.1", 3L, "13888888888"),
                new UserPhoneIPDto("127.0.0.1", 4L, "13888888888"),
                new UserPhoneIPDto("127.0.0.1", 5L, "13888888888")
        );
        messageSmsDto.setUserPhoneIPDtos(userPhoneIPDtos);


        SendResult sendResultSms = rocketMQTemplate.syncSend(BusinessConstants.ROCKETMQ_COURSE_PUBLISH_MESSAGE_TOPIC +
                        ":" + BusinessConstants.ROCKETMQ_COURSE_PUBLISH_MESSAGE_TAGS_SMS,
                MessageBuilder.withPayload(JSONObject.toJSONString(messageSmsDto)).build());
        log.info("短信消息发送成功：{}", sendResultSms);

        //邮件消息推送
        MessageEmailDto messageEmailDto = new MessageEmailDto();
        messageEmailDto.setTitle("课程上线通知");
        messageEmailDto.setContent("尊敬的客户，Hadoop课程已上线，请查收......");
        //原则上应该远程调用user服务查询 目前使用假的数据
        List<UserEmailDto> userEmailDtos = Arrays.asList(
                new UserEmailDto( 1L, "13888888888@163.com"),
                new UserEmailDto( 2L, "13888888888@163.com"),
                new UserEmailDto( 3L, "13888888888@163.com"),
                new UserEmailDto( 4L, "13888888888@163.com"),
                new UserEmailDto( 5L, "13888888888@163.com")
        );
        messageEmailDto.setUserEmailDtos(userEmailDtos);

        SendResult sendResultEmail = rocketMQTemplate.syncSend(BusinessConstants.ROCKETMQ_COURSE_PUBLISH_MESSAGE_TOPIC +
                        ":" + BusinessConstants.ROCKETMQ_COURSE_PUBLISH_MESSAGE_TAGS_EMAIL,
                MessageBuilder.withPayload(JSONObject.toJSONString(messageEmailDto)).build());
        log.info("邮件消息发送成功：{}", sendResultEmail);
    }





}
