<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="새 비밀번호 설정" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>새 비밀번호 설정</h2>
	<div class="info">임시 비밀번호로 로그인했습니다. 새 비밀번호를 설정해야 다른 기능을 이용할 수 있습니다.</div>
	<div class="box" style="max-width:560px;">
		<form action="${ ctx }/member/changePassword.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<table class="form">
				<tr>
					<th>현재(임시) 비밀번호</th>
					<td><input type="password" name="currentPassword" required></td>
				</tr>
				<tr>
					<th>새 비밀번호</th>
					<td><input type="password" name="newPassword" maxlength="50" required> <span class="muted">8~50자</span></td>
				</tr>
				<tr>
					<th>새 비밀번호 확인</th>
					<td><input type="password" name="newPassword2" maxlength="50" required></td>
				</tr>
			</table>
			<div class="actions"><button type="submit">변경</button></div>
		</form>
	</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
