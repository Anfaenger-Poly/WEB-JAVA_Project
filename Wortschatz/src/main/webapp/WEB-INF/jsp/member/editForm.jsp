<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="내 정보 수정" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>내 정보 수정</h2>
	<c:if test="${ empty member.secQuestion }">
		<div class="info">보안 질문이 등록되어 있지 않습니다. 등록하지 않으면 비밀번호를 잊었을 때 비밀번호 문의를 할 수 없습니다.</div>
	</c:if>
	<div class="box" style="max-width:700px;">
		<form action="${ ctx }/member/edit.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<table class="form">
				<tr>
					<th>아이디</th>
					<td><c:out value="${ member.id }" /> <span class="muted">(수정 불가)</span></td>
				</tr>
				<tr>
					<th>이름</th>
					<td><input type="text" name="name" value="${ fn:escapeXml(member.name) }" maxlength="50" required></td>
				</tr>
				<tr>
					<th>이메일</th>
					<td><input type="email" name="email" value="${ fn:escapeXml(member.email) }" maxlength="100" required></td>
				</tr>
				<tr>
					<th>보안 질문</th>
					<td>
						<select name="secQuestion">
							<c:if test="${ empty member.secQuestion }"><option value="0">-- 선택 --</option></c:if>
							<c:forEach var="q" items="${ applicationScope.securityQuestions }">
								<option value="${ q.key }" ${ member.secQuestion == q.key ? 'selected' : '' }><c:out value="${ q.value }" /></option>
							</c:forEach>
						</select>
					</td>
				</tr>
				<tr>
					<th>보안 질문의 답</th>
					<td><input type="text" name="secAnswer" maxlength="100" autocomplete="off">
						<div class="muted">바꿀 때만 입력하세요. (질문을 바꾸거나 처음 등록할 때는 필수)</div></td>
				</tr>
				<tr>
					<th>새 비밀번호</th>
					<td><input type="password" name="newPassword" maxlength="50"> <span class="muted">바꿀 때만 입력 (8~50자)</span></td>
				</tr>
				<tr>
					<th>새 비밀번호 확인</th>
					<td><input type="password" name="newPassword2" maxlength="50"></td>
				</tr>
				<tr>
					<th>현재 비밀번호</th>
					<td><input type="password" name="currentPassword" required> <span class="muted">수정하려면 반드시 입력</span></td>
				</tr>
			</table>
			<div class="actions">
				<button type="submit">수정</button>
				<a href="${ ctx }/member/withdrawForm.do" style="margin-left:auto;">회원 탈퇴</a>
			</div>
		</form>
	</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
