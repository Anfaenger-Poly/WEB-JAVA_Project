<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="시험 결과" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>시험 결과 - <c:out value="${ test.bookName }" /></h2>
	<div class="box">
		<div class="score">${ test.correctCnt } / ${ test.questionCount }</div>
		<p class="muted">${ test.testTypeName } · 제출 ${ test.submitAt }</p>
		<c:if test="${ not empty test.bookNo }">
			<div class="actions">
				<a class="btn" href="${ ctx }/test/startForm.do?bookNo=${ test.bookNo }">다시 시험</a>
				<a class="btn light" href="${ ctx }/test/wrongList.do?bookNo=${ test.bookNo }">오답 목록</a>
			</div>
		</c:if>
	</div>

	<table class="list">
		<tr>
			<th width="6%">번호</th>
			<th>문제</th>
			<th width="25%">내 답</th>
			<th width="25%">정답</th>
			<th width="8%">결과</th>
		</tr>
		<c:forEach var="q" items="${ questions }">
			<tr>
				<td>${ q.questionNo }</td>
				<td><c:out value="${ q.question }" /></td>
				<td><c:out value="${ q.selectedText }" /></td>
				<td><c:out value="${ q.answerText }" /></td>
				<td>${ q.correct == 'Y' ? '<span class="correct">O</span>' : '<span class="wrong">X</span>' }</td>
			</tr>
		</c:forEach>
	</table>
	<p><a href="${ ctx }/test/list.do">시험 기록 목록</a></p>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
