<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="회원 상세" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>회원 상세</h2>
	<div class="box" style="max-width:640px;">
		<table class="form">
			<tr><th>아이디</th><td><c:out value="${ member.id }" /></td></tr>
			<tr><th>이름</th><td><c:out value="${ member.name }" /></td></tr>
			<tr><th>이메일</th><td><c:out value="${ member.email }" /></td></tr>
			<tr><th>가입일</th><td>${ member.regDate }</td></tr>
			<tr><th>만든 단어집 수</th><td>${ member.bookCount }</td></tr>
			<tr><th>구분</th><td>${ member.admin ? '관리자' : '일반 회원' }</td></tr>
		</table>
		<c:if test="${ not member.admin }">
			<form class="actions" action="${ ctx }/admin/member/delete.do" method="post"
			      onsubmit="return confirm('이 회원을 강제 탈퇴시키겠습니까? 회원의 모든 데이터가 삭제됩니다.')">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="memberNo" value="${ member.memberNo }">
				<button type="submit" class="danger">강제 탈퇴</button>
			</form>
		</c:if>
	</div>
	<p><a href="${ ctx }/admin/member/list.do">회원 목록</a></p>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
