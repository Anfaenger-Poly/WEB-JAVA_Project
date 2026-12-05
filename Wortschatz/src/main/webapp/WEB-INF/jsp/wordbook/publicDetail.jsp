<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="공개 단어집" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2><c:out value="${ book.name }" /></h2>
	<div class="box">
		<p style="white-space: pre-wrap; margin-top:0;"><c:out value="${ book.description }" /></p>
		<p class="muted">작성자 <c:out value="${ book.ownerId }" /> · 단어 ${ book.wordCount }개 · 공개일 ${ book.publicAt }</p>

		<c:if test="${ book.memberNo != me.memberNo }">
			<form class="actions" action="${ ctx }/wordbook/copy.do" method="post">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="bookNo" value="${ book.bookNo }">
				새 단어집 이름
				<input type="text" name="name" value="${ fn:escapeXml(book.name) }" maxlength="100" required>
				<button type="submit">내 단어집으로 복사</button>
			</form>
			<p class="muted">복사하면 내 단어집(비공개)으로 만들어지고, 그 단어집으로 시험을 볼 수 있습니다.</p>
		</c:if>
	</div>

	<table class="list">
		<tr>
			<th width="25%">단어</th>
			<th width="12%">품사</th>
			<th>뜻</th>
		</tr>
		<c:forEach var="w" items="${ wordList }">
			<tr>
				<td><c:out value="${ w.word }" /></td>
				<td><c:out value="${ w.pos }" /></td>
				<td><c:out value="${ w.meaning }" /></td>
			</tr>
		</c:forEach>
	</table>
	<p><a href="${ ctx }/wordbook/publicList.do">공개 단어집 목록</a></p>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
