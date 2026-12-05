<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="비밀번호 문의 답변" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>비밀번호 문의 답변</h2>
	<div class="box">
		<table class="form">
			<tr><th>아이디</th><td><c:out value="${ inquiry.id }" /></td></tr>
			<tr><th>처리 상태</th><td><span class="badge ${ inquiry.status }">${ inquiry.statusName }</span></td></tr>
			<tr><th>접수일</th><td>${ inquiry.regDate }</td></tr>
			<tr><th>처리일</th><td>${ inquiry.processedAt }</td></tr>
			<tr><th>관리자 답변</th><td style="white-space: pre-wrap;"><c:out value="${ inquiry.answer }" /></td></tr>
		</table>

		<c:choose>
			<c:when test="${ inquiry.canViewTemp }">
				<%-- 조회 화면을 여는 것만으로는 공개하지 않음 : 별도 POST 요청으로 한 번만 --%>
				<form action="${ ctx }/pwdInquiry/view.do" method="post" class="actions"
				      onsubmit="return confirm('임시 비밀번호는 한 번만 볼 수 있습니다. 지금 확인하시겠습니까?')">
					<input type="hidden" name="csrfToken" value="${ csrf }">
					<input type="hidden" name="pinqNo" value="${ inquiry.pinqNo }">
					<button type="submit">임시 비밀번호 보기</button>
					<span class="muted">10분 안에 눌러야 합니다.</span>
				</form>
			</c:when>
			<c:when test="${ inquiry.tempViewed == 'Y' }">
				<p class="muted">임시 비밀번호를 이미 확인했습니다.</p>
			</c:when>
		</c:choose>
	</div>
	<a class="btn light" href="${ ctx }/login.do">로그인으로</a>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
