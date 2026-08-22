package com.eduforge.controller;

import com.eduforge.dao.*;
import com.eduforge.model.*;
import com.eduforge.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/courses", "/semesters", "/subjects", "/topics"})
public class CourseServlet extends HttpServlet {

    private CourseDAO courseDAO = new CourseDAO();
    private SemesterDAO semesterDAO = new SemesterDAO();
    private SubjectDAO subjectDAO = new SubjectDAO();
    private TopicDAO topicDAO = new TopicDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();

        if ("/courses".equals(path)) {
            List<Course> courses = courseDAO.getAllCourses();
            req.setAttribute("courses", courses);
            req.getRequestDispatcher("/WEB-INF/jsp/student/courses.jsp").forward(req, resp);
        } else if ("/semesters".equals(path)) {
            String courseIdStr = req.getParameter("courseId");
            if (courseIdStr != null) {
                int courseId = Integer.parseInt(courseIdStr);
                Course course = courseDAO.getCourseById(courseId);
                List<Semester> semesters = semesterDAO.getSemestersByCourse(courseId);
                req.setAttribute("course", course);
                req.setAttribute("semesters", semesters);
                req.getRequestDispatcher("/WEB-INF/jsp/student/semesters.jsp").forward(req, resp);
            } else {
                resp.sendRedirect(req.getContextPath() + "/courses");
            }
        } else if ("/subjects".equals(path)) {
            String semesterIdStr = req.getParameter("semesterId");
            if (semesterIdStr != null) {
                int semesterId = Integer.parseInt(semesterIdStr);
                Semester semester = semesterDAO.getSemesterById(semesterId);
                List<Subject> subjects = subjectDAO.getSubjectsBySemester(semesterId);
                req.setAttribute("semester", semester);
                req.setAttribute("subjects", subjects);
                req.getRequestDispatcher("/WEB-INF/jsp/student/subjects.jsp").forward(req, resp);
            } else {
                resp.sendRedirect(req.getContextPath() + "/courses");
            }
        } else if ("/topics".equals(path)) {
            String subjectIdStr = req.getParameter("subjectId");
            if (subjectIdStr != null) {
                int subjectId = Integer.parseInt(subjectIdStr);
                Subject subject = subjectDAO.getSubjectById(subjectId);
                List<Topic> topics = topicDAO.getTopicsBySubject(subjectId);
                req.setAttribute("subject", subject);
                req.setAttribute("topics", topics);
                req.getRequestDispatcher("/WEB-INF/jsp/student/topics.jsp").forward(req, resp);
            } else {
                resp.sendRedirect(req.getContextPath() + "/courses");
            }
        }
    }
}
