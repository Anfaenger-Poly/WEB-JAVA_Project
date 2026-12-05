<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="단어집 상세" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2><c:out value="${ book.name }" />
		<span class="badge ${ book.publicBook ? 'public' : '' }">${ book.publicBook ? '공개' : '비공개' }</span></h2>

	<div class="box">
		<p style="white-space: pre-wrap; margin-top:0;"><c:out value="${ book.description }" /></p>
		<c:if test="${ book.copied }">
			<p class="muted">출처 : <c:out value="${ book.srcBookName }" /> (작성자 <c:out value="${ book.srcOwnerId }" />)</p>
		</c:if>
		<p class="muted">단어 ${ book.wordCount }개 · 만든 날짜 ${ book.regDate }</p>

		<div class="actions">
			<a class="btn" href="${ ctx }/test/startForm.do?bookNo=${ book.bookNo }">시험 보기</a>
			<a class="btn light" href="${ ctx }/test/wrongList.do?bookNo=${ book.bookNo }">오답 목록</a>
			<a class="btn light" href="${ ctx }/word/list.do">단어 더 담기</a>
			<a class="btn light" href="${ ctx }/wordbook/editForm.do?bookNo=${ book.bookNo }">이름·설명 수정</a>

			<form class="inline" action="${ ctx }/wordbook/visibility.do" method="post">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="bookNo" value="${ book.bookNo }">
				<input type="hidden" name="isPublic" value="${ book.publicBook ? 'N' : 'Y' }">
				<button type="submit" class="light">${ book.publicBook ? '비공개로 전환' : '공개하기' }</button>
			</form>

			<form class="inline" action="${ ctx }/wordbook/delete.do" method="post"
			      onsubmit="return confirm('단어집을 삭제하시겠습니까? 오답 목록도 함께 삭제됩니다. (시험 기록은 남습니다)')">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="bookNo" value="${ book.bookNo }">
				<button type="submit" class="danger">삭제</button>
			</form>
		</div>
	</div>

	<h3>담긴 단어</h3>
	<c:choose>
		<c:when test="${ empty wordList }">
			<div class="info">담긴 단어가 없습니다. <a href="${ ctx }/word/list.do">단어 목록</a>에서 골라 담아 보세요.</div>
		</c:when>
		<c:otherwise>
			<form action="${ ctx }/wordbook/removeWords.do" method="post"
			      onsubmit="return confirm('선택한 단어를 단어집에서 뺄까요? (공용 단어는 삭제되지 않습니다)')">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="bookNo" value="${ book.bookNo }">
				<table class="list">
					<tr>
						<th width="5%"><input type="checkbox" onclick="document.querySelectorAll('.pick').forEach(c => c.checked = this.checked)"></th>
						<th width="25%">단어</th>
						<th width="12%">품사</th>
						<th>뜻</th>
					</tr>
					<c:forEach var="w" items="${ wordList }">
						<tr>
							<td><input type="checkbox" class="pick" name="wordNo" value="${ w.wordNo }"></td>
							<td><a href="${ ctx }/word/detail.do?wordNo=${ w.wordNo }"><c:out value="${ w.word }" /></a></td>
							<td><c:out value="${ w.pos }" /></td>
							<td><c:out value="${ w.meaning }" /></td>
						</tr>
					</c:forEach>
				</table>
				<div class="actions"><button type="submit" class="light">선택한 단어 빼기</button></div>
			</form>
		</c:otherwise>
	</c:choose>
	<p><a href="${ ctx }/wordbook/myList.do">내 단어집 목록</a></p>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
