<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="단어집 수정" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>단어집 수정</h2>
	<div class="box" style="max-width:700px;">
		<form action="${ ctx }/wordbook/edit.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<input type="hidden" name="bookNo" value="${ book.bookNo }">
			<table class="form">
				<tr>
					<th>이름</th>
					<td><input type="text" name="name" class="wide" value="${ fn:escapeXml(book.name) }" maxlength="100" required></td>
				</tr>
				<tr>
					<th>설명</th>
					<td><textarea name="description" class="wide" rows="3" maxlength="500"><c:out value="${ book.description }" /></textarea></td>
				</tr>
			</table>
			<div class="actions">
				<button type="submit">저장</button>
				<a href="${ ctx }/wordbook/detail.do?bookNo=${ book.bookNo }">취소</a>
			</div>
		</form>
	</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
