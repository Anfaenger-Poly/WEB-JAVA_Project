<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="오류" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<c:set var="code" value="${ requestScope['jakarta.servlet.error.status_code'] }" />
	<div class="error">
		<c:choose>
			<c:when test="${ code == 403 }">접근 권한이 없습니다.</c:when>
			<c:when test="${ code == 404 }">요청한 화면을 찾을 수 없습니다.</c:when>
			<c:when test="${ code == 405 }">잘못된 방식의 요청입니다.</c:when>
			<c:otherwise>처리 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.</c:otherwise>
		</c:choose>
	</div>
	<a class="btn light" href="${ ctx }/wordbook/myList.do">처음으로</a>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
