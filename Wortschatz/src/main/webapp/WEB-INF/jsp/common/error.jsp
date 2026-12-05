<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="안내" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<div class="actions">
		<button type="button" class="light" onclick="history.back()">이전 화면</button>
		<a class="btn light" href="${ ctx }/wordbook/myList.do">처음으로</a>
	</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
