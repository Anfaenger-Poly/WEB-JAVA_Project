<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="단어 상세" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2><c:out value="${ word.word }" /></h2>
	<div class="box">
		<table class="form">
			<tr><th>단어</th><td><c:out value="${ word.word }" /></td></tr>
			<tr><th>품사</th><td><c:out value="${ word.pos }" /></td></tr>
			<tr><th>뜻</th><td><c:out value="${ word.meaning }" /></td></tr>
			<tr><th>문법 정보</th><td><c:out value="${ word.grammar }" /></td></tr>
			<tr><th>예문</th><td style="white-space: pre-wrap;"><c:out value="${ word.example }" /></td></tr>
		</table>

		<form class="actions" action="${ ctx }/wordbook/addWords.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<input type="hidden" name="wordNo" value="${ word.wordNo }">
			내 단어집에
			<select name="bookNo">
				<option value="0">+ 새 단어집 만들어 담기</option>
				<c:forEach var="b" items="${ myBooks }">
					<option value="${ b.bookNo }"><c:out value="${ b.name }" /></option>
				</c:forEach>
			</select>
			<button type="submit">담기</button>
		</form>
	</div>

	<c:if test="${ me.admin }">
		<div class="actions">
			<a class="btn light" href="${ ctx }/admin/word/editForm.do?wordNo=${ word.wordNo }">수정</a>
			<form class="inline" action="${ ctx }/admin/word/delete.do" method="post"
			      onsubmit="return confirm('이 단어가 담긴 단어집 ${ bookCount }개에서도 함께 빠집니다. 삭제하시겠습니까?')">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="wordNo" value="${ word.wordNo }">
				<button type="submit" class="danger">삭제</button>
			</form>
		</div>
	</c:if>
	<p><a href="${ ctx }/word/list.do">목록으로</a></p>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
