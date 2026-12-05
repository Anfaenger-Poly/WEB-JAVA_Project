<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="단어 추가 문의" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>단어 추가 문의</h2>
	<div class="actions" style="margin:0 0 14px;">
		<a class="btn" href="${ ctx }/inquiry/writeForm.do">+ 문의하기</a>
	</div>
	<c:choose>
		<c:when test="${ empty inquiryList }">
			<div class="info">등록한 문의가 없습니다.</div>
		</c:when>
		<c:otherwise>
			<table class="list">
				<tr>
					<th>요청 단어</th>
					<th width="12%">품사</th>
					<th width="12%">상태</th>
					<th width="15%">접수일</th>
				</tr>
				<c:forEach var="i" items="${ inquiryList }">
					<tr>
						<td><a href="${ ctx }/inquiry/detail.do?inqNo=${ i.inqNo }"><c:out value="${ i.word }" /></a></td>
						<td><c:out value="${ i.pos }" /></td>
						<td><span class="badge ${ i.status }">${ i.statusName }</span></td>
						<td>${ i.regDate }</td>
					</tr>
				</c:forEach>
			</table>
		</c:otherwise>
	</c:choose>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
