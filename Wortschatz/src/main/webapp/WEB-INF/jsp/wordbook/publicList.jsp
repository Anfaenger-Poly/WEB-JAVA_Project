<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="공개 단어집" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>공개 단어집</h2>
	<form class="search" action="${ ctx }/wordbook/publicList.do" method="get">
		<input type="text" name="keyword" value="${ fn:escapeXml(param.keyword) }" placeholder="단어집 이름 또는 작성자 아이디">
		<button type="submit">검색</button>
	</form>

	<c:choose>
		<c:when test="${ empty bookList }">
			<div class="info">공개된 단어집이 없습니다.</div>
		</c:when>
		<c:otherwise>
			<table class="list">
				<tr>
					<th>단어집 이름</th>
					<th width="18%">작성자</th>
					<th width="10%">단어 수</th>
					<th width="15%">공개일</th>
				</tr>
				<c:forEach var="b" items="${ bookList }">
					<tr>
						<td><a href="${ ctx }/wordbook/publicDetail.do?bookNo=${ b.bookNo }"><c:out value="${ b.name }" /></a></td>
						<td><c:out value="${ b.ownerId }" /></td>
						<td>${ b.wordCount }</td>
						<td>${ b.publicAt }</td>
					</tr>
				</c:forEach>
			</table>
		</c:otherwise>
	</c:choose>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
