<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="회원가입" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>회원가입</h2>
	<div class="box" style="max-width:640px;">
		<form action="${ ctx }/member/join.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<table class="form">
				<tr>
					<th>아이디</th>
					<td><input type="text" name="id" value="${ fn:escapeXml(param.id) }" maxlength="20" required>
						<div class="muted">영문·숫자·밑줄 4~20자</div></td>
				</tr>
				<tr>
					<th>비밀번호</th>
					<td><input type="password" name="password" maxlength="50" required> <span class="muted">8~50자</span></td>
				</tr>
				<tr>
					<th>비밀번호 확인</th>
					<td><input type="password" name="password2" maxlength="50" required></td>
				</tr>
				<tr>
					<th>이름</th>
					<td><input type="text" name="name" value="${ fn:escapeXml(param.name) }" maxlength="50" required></td>
				</tr>
				<tr>
					<th>이메일</th>
					<td><input type="email" name="email" value="${ fn:escapeXml(param.email) }" maxlength="100" required>
						<div class="muted">인증하지 않으며, 비밀번호 문의 때 본인 확인에만 사용합니다.</div></td>
				</tr>
				<tr>
					<th>보안 질문</th>
					<td>
						<select name="secQuestion" required>
							<option value="">-- 선택 --</option>
							<c:forEach var="q" items="${ applicationScope.securityQuestions }">
								<option value="${ q.key }" ${ param.secQuestion == q.key ? 'selected' : '' }><c:out value="${ q.value }" /></option>
							</c:forEach>
						</select>
					</td>
				</tr>
				<tr>
					<th>보안 질문의 답</th>
					<td><input type="text" name="secAnswer" maxlength="100" autocomplete="off" required>
						<div class="muted">앞뒤 공백과 대소문자는 구분하지 않습니다. 저장 후에는 다시 보여 주지 않습니다.</div></td>
				</tr>
			</table>
			<div class="actions">
				<button type="submit">가입하기</button>
				<a href="${ ctx }/login.do">로그인으로</a>
			</div>
		</form>
	</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
