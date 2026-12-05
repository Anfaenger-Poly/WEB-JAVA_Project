<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="회원 탈퇴" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>회원 탈퇴</h2>
	<div class="info">탈퇴하면 내 단어집, 시험 기록, 오답 목록, 문의가 모두 삭제되며 되돌릴 수 없습니다.</div>
	<div class="box" style="max-width:480px;">
		<form action="${ ctx }/member/withdraw.do" method="post"
		      onsubmit="return confirm('정말 탈퇴하시겠습니까? 모든 데이터가 삭제됩니다.')">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<table class="form">
				<tr>
					<th>현재 비밀번호</th>
					<td><input type="password" name="password" required></td>
				</tr>
			</table>
			<div class="actions"><button type="submit" class="danger">탈퇴하기</button></div>
		</form>
	</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
