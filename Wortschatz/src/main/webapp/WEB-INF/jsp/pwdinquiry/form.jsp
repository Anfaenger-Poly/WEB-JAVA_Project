<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="비밀번호 문의" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>비밀번호 문의</h2>
	<p class="muted">비밀번호를 잊었다면 문의를 접수하세요. 관리자가 확인 후 임시 비밀번호를 발급하면, 아래 '답변 조회'에서 한 번만 볼 수 있습니다.</p>

	<h3>1. 문의 접수</h3>
	<div class="box">
		<form action="${ ctx }/pwdInquiry/submit.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<table class="form">
				<tr><th>아이디</th><td><input type="text" name="id" maxlength="30" required></td></tr>
				<tr><th>이름</th><td><input type="text" name="name" maxlength="50" required></td></tr>
				<tr><th>이메일</th><td><input type="email" name="email" maxlength="100" required></td></tr>
				<tr>
					<th>보안 질문</th>
					<td>
						<select name="secQuestion" required>
							<option value="">-- 선택 --</option>
							<c:forEach var="q" items="${ applicationScope.securityQuestions }">
								<option value="${ q.key }"><c:out value="${ q.value }" /></option>
							</c:forEach>
						</select>
					</td>
				</tr>
				<tr><th>보안 질문의 답</th><td><input type="text" name="secAnswer" maxlength="100" autocomplete="off" required></td></tr>
			</table>
			<div class="actions"><button type="submit">접수</button></div>
		</form>
	</div>

	<h3>2. 답변 조회</h3>
	<div class="box">
		<form action="${ ctx }/pwdInquiry/lookup.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<table class="form">
				<tr><th>아이디</th><td><input type="text" name="id" maxlength="30" required></td></tr>
				<tr><th>이름</th><td><input type="text" name="name" maxlength="50" required></td></tr>
				<tr><th>조회용 문의번호</th><td><input type="text" name="lookupNo" maxlength="40" autocomplete="off" required></td></tr>
			</table>
			<div class="actions"><button type="submit">조회</button></div>
		</form>
	</div>
	<a href="${ ctx }/login.do">로그인으로</a>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
