<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="단어 목록" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>단어 목록</h2>

	<form class="search" action="${ ctx }/word/list.do" method="get">
		<input type="text" name="keyword" value="${ fn:escapeXml(param.keyword) }" placeholder="단어 또는 뜻">
		<select name="pos">
			<option value="">전체 품사</option>
			<c:forEach var="p" items="${ applicationScope.posList }">
				<option value="${ p }" ${ param.pos == p ? 'selected' : '' }>${ p }</option>
			</c:forEach>
			<option value="미지정" ${ param.pos == '미지정' ? 'selected' : '' }>미지정</option>
		</select>
		<button type="submit">검색</button>
		<c:if test="${ me.admin }"><a class="btn light" href="${ ctx }/admin/word/writeForm.do">+ 단어 등록</a></c:if>
	</form>

	<c:choose>
		<c:when test="${ empty wordPage.list }">
			<div class="info">검색 결과가 없습니다. 찾는 단어가 없다면 <a href="${ ctx }/inquiry/writeForm.do">단어 추가 문의</a>를 남겨 주세요.</div>
		</c:when>
		<c:otherwise>
			<form action="${ ctx }/wordbook/addWords.do" method="post">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<table class="list">
					<tr>
						<th width="5%"><input type="checkbox" onclick="document.querySelectorAll('.pick').forEach(c => c.checked = this.checked)"></th>
						<th width="25%">단어</th>
						<th width="12%">품사</th>
						<th>뜻</th>
					</tr>
					<c:forEach var="w" items="${ wordPage.list }">
						<tr>
							<td><input type="checkbox" class="pick" name="wordNo" value="${ w.wordNo }"></td>
							<td><a href="${ ctx }/word/detail.do?wordNo=${ w.wordNo }"><c:out value="${ w.word }" /></a></td>
							<td><c:out value="${ w.pos }" /></td>
							<td><c:out value="${ w.meaning }" /></td>
						</tr>
					</c:forEach>
				</table>

				<div class="actions">
					선택한 단어를
					<select name="bookNo">
						<option value="0">+ 새 단어집 만들어 담기</option>
						<c:forEach var="b" items="${ myBooks }">
							<option value="${ b.bookNo }"><c:out value="${ b.name }" /></option>
						</c:forEach>
					</select>
					<button type="submit">담기</button>
				</div>
			</form>

			<c:url var="baseUrl" value="/word/list.do">
				<c:param name="keyword" value="${ param.keyword }" />
				<c:param name="pos" value="${ param.pos }" />
			</c:url>
			<div class="pager">
				<c:if test="${ wordPage.hasPrev }"><a href="${ baseUrl }&page=${ wordPage.page - 1 }">&laquo; 이전</a></c:if>
				<span>${ wordPage.page } / ${ wordPage.totalPages } (총 ${ wordPage.total }개)</span>
				<c:if test="${ wordPage.hasNext }"><a href="${ baseUrl }&page=${ wordPage.page + 1 }">다음 &raquo;</a></c:if>
			</div>
		</c:otherwise>
	</c:choose>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
