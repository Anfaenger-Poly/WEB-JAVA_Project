<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="시험 기록" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>시험 기록</h2>
	<c:choose>
		<c:when test="${ empty testList }">
			<div class="info">아직 제출한 시험이 없습니다.</div>
		</c:when>
		<c:otherwise>
			<table class="list">
				<tr>
					<th width="20%">시험 일시</th>
					<th>단어집</th>
					<th width="16%">종류</th>
					<th width="12%">점수</th>
				</tr>
				<c:forEach var="t" items="${ testList }">
					<tr>
						<td><a href="${ ctx }/test/result.do?testNo=${ t.testNo }">${ t.submitAt }</a></td>
						<td><c:out value="${ t.bookName }" /><c:if test="${ empty t.bookNo }"> <span class="muted">(삭제된 단어집)</span></c:if></td>
						<td>${ t.testTypeName }</td>
						<td>${ t.correctCnt } / ${ t.questionCount }</td>
					</tr>
				</c:forEach>
			</table>
		</c:otherwise>
	</c:choose>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
