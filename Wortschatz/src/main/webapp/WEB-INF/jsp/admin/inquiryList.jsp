<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="단어 추가 문의 처리" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>단어 추가 문의 처리</h2>
	<form class="search" action="${ ctx }/admin/inquiry/list.do" method="get">
		<select name="status">
			<option value="">전체 상태</option>
			<option value="RECEIVED" ${ param.status == 'RECEIVED' ? 'selected' : '' }>접수</option>
			<option value="PROCESSING" ${ param.status == 'PROCESSING' ? 'selected' : '' }>처리 중</option>
			<option value="DONE" ${ param.status == 'DONE' ? 'selected' : '' }>완료</option>
			<option value="REJECTED" ${ param.status == 'REJECTED' ? 'selected' : '' }>반려</option>
		</select>
		<button type="submit">보기</button>
	</form>
	<c:choose>
		<c:when test="${ empty inquiryList }">
			<div class="info">문의가 없습니다.</div>
		</c:when>
		<c:otherwise>
			<table class="list">
				<tr>
					<th>요청 단어</th>
					<th width="18%">회원 아이디</th>
					<th width="12%">상태</th>
					<th width="15%">접수일</th>
				</tr>
				<c:forEach var="i" items="${ inquiryList }">
					<tr>
						<td><a href="${ ctx }/admin/inquiry/detail.do?inqNo=${ i.inqNo }"><c:out value="${ i.word }" /></a>
							<span class="muted">(<c:out value="${ i.pos }" />)</span></td>
						<td><c:out value="${ i.memberId }" /></td>
						<td><span class="badge ${ i.status }">${ i.statusName }</span></td>
						<td>${ i.regDate }</td>
					</tr>
				</c:forEach>
			</table>
		</c:otherwise>
	</c:choose>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
