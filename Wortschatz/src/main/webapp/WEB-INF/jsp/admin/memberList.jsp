<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="회원 관리" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>회원 관리</h2>
	<form class="search" action="${ ctx }/admin/member/list.do" method="get">
		<input type="text" name="keyword" value="${ fn:escapeXml(param.keyword) }" placeholder="아이디 또는 이름">
		<button type="submit">검색</button>
	</form>
	<c:choose>
		<c:when test="${ empty memberList }">
			<div class="info">검색 결과가 없습니다.</div>
		</c:when>
		<c:otherwise>
			<table class="list">
				<tr>
					<th>아이디</th>
					<th>이름</th>
					<th>이메일</th>
					<th width="14%">가입일</th>
					<th width="12%">구분</th>
					<th width="12%"></th>
				</tr>
				<c:forEach var="m" items="${ memberList }">
					<tr>
						<td><a href="${ ctx }/admin/member/detail.do?memberNo=${ m.memberNo }"><c:out value="${ m.id }" /></a></td>
						<td><c:out value="${ m.name }" /></td>
						<td><c:out value="${ m.email }" /></td>
						<td>${ m.regDate }</td>
						<td>${ m.admin ? '관리자' : '일반 회원' }</td>
						<td>
							<c:if test="${ not m.admin }">
								<form class="inline" action="${ ctx }/admin/member/delete.do" method="post"
								      onsubmit="return confirm('[${ fn:escapeXml(m.id) }] 회원을 강제 탈퇴시키겠습니까? 회원의 모든 데이터가 삭제됩니다.')">
									<input type="hidden" name="csrfToken" value="${ csrf }">
									<input type="hidden" name="memberNo" value="${ m.memberNo }">
									<button type="submit" class="danger">강제 탈퇴</button>
								</form>
							</c:if>
						</td>
					</tr>
				</c:forEach>
			</table>
		</c:otherwise>
	</c:choose>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
