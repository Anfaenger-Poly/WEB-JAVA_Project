<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="로그인" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>로그인</h2>
	<div class="box" style="max-width:480px;">
		<form action="${ ctx }/loginProcess.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<table class="form">
				<tr>
					<th>아이디</th>
					<td><input type="text" name="id" value="${ fn:escapeXml(param.id) }" required autofocus></td>
				</tr>
				<tr>
					<th>비밀번호</th>
					<td><input type="password" name="password" required></td>
				</tr>
			</table>
			<div class="actions">
				<button type="submit">로그인</button>
				<a href="${ ctx }/member/joinForm.do">회원가입</a> |
				<a href="${ ctx }/pwdInquiry/form.do">비밀번호 문의</a>
			</div>
		</form>
	</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
