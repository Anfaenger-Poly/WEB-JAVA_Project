<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="비밀번호 문의 상세" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>비밀번호 문의 상세</h2>
	<div class="box">
		<%-- 조회용 문의번호, 보안 질문의 답, 비밀번호, 임시 비밀번호는 표시하지 않음 --%>
		<table class="form">
			<tr><th>아이디</th><td><c:out value="${ inquiry.id }" /></td></tr>
			<tr><th>입력한 이름</th><td><c:out value="${ inquiry.inputName }" /></td></tr>
			<tr><th>입력한 이메일</th><td><c:out value="${ inquiry.inputEmail }" /></td></tr>
			<tr>
				<th>현재 가입 정보와 일치</th>
				<td>${ inquiry.stillMatches ? '<span class="correct">일치</span>' : '<span class="wrong">불일치 (접수 뒤 가입 정보가 바뀌었거나 탈퇴)</span>' }</td>
			</tr>
			<tr><th>처리 상태</th><td><span class="badge ${ inquiry.status }">${ inquiry.statusName }</span></td></tr>
			<tr><th>접수일</th><td>${ inquiry.regDate }</td></tr>
			<tr><th>처리 관리자</th><td><c:out value="${ inquiry.adminId }" /></td></tr>
			<tr><th>처리일</th><td>${ inquiry.processedAt }</td></tr>
			<tr><th>답변</th><td style="white-space: pre-wrap;"><c:out value="${ inquiry.answer }" /></td></tr>
		</table>

		<c:if test="${ inquiry.status == 'RECEIVED' }">
			<form class="actions" action="${ ctx }/admin/pwdInquiry/process.do" method="post">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="pinqNo" value="${ inquiry.pinqNo }">
				<input type="hidden" name="action" value="start">
				<button type="submit">처리 시작</button>
			</form>
		</c:if>

		<c:if test="${ inquiry.status == 'PROCESSING' }">
			<form class="actions" action="${ ctx }/admin/pwdInquiry/process.do" method="post"
			      onsubmit="return confirm('임시 비밀번호를 발급하시겠습니까? (이전 임시 비밀번호는 폐기됩니다)')">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="pinqNo" value="${ inquiry.pinqNo }">
				<input type="hidden" name="action" value="issue">
				<button type="submit" ${ inquiry.stillMatches ? '' : 'disabled' }>임시 비밀번호 발급 (완료)</button>
			</form>
			<form class="actions" action="${ ctx }/admin/pwdInquiry/process.do" method="post">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="pinqNo" value="${ inquiry.pinqNo }">
				<input type="hidden" name="action" value="reject">
				<input type="text" name="reason" placeholder="반려 사유" maxlength="1000" style="width:60%;" required>
				<button type="submit" class="danger">반려</button>
			</form>
		</c:if>
	</div>
	<p><a href="${ ctx }/admin/pwdInquiry/list.do">목록으로</a></p>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
