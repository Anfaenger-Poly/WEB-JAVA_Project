<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%-- 시작 페이지 : 내 단어집 목록으로 (로그인하지 않았으면 DispatcherServlet 이 로그인 화면으로 보냄) --%>
<% response.sendRedirect(request.getContextPath() + "/wordbook/myList.do"); %>
