<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="오답 목록" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>오답 목록 - <c:out value="${ book.name }" /></h2>
	<c:choose>
		<c:when test="${ empty wrongList }">
			<div class="info">오답 목록이 비어 있습니다.</div>
		</c:when>
		<c:otherwise>
			<div class="actions" style="margin:0 0 14px;">
				<a class="btn" href="${ ctx }/test/startForm.do?bookNo=${ book.bookNo }&type=WRONG">오답 다시 풀기</a>
			</div>
			<table class="list">
				<tr>
					<th width="25%">단어</th>
					<th>뜻</th>
					<th width="12%">틀린 횟수</th>
					<th width="16%">마지막 오답일</th>
				</tr>
				<c:forEach var="w" items="${ wrongList }">
					<tr>
						<td><c:out value="${ w.word }" /></td>
						<td><c:out value="${ w.meaning }" /></td>
						<td>${ w.wrongCnt }</td>
						<td>${ w.lastWrongAt }</td>
					</tr>
				</c:forEach>
			</table>
		</c:otherwise>
	</c:choose>
	<p><a href="${ ctx }/wordbook/detail.do?bookNo=${ book.bookNo }">단어집으로</a></p>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
