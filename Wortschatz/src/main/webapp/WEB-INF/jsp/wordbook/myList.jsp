<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="내 단어집" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>내 단어집</h2>
	<div class="actions" style="margin:0 0 14px;">
		<a class="btn" href="${ ctx }/wordbook/createForm.do">+ 새 단어집</a>
		<a class="btn light" href="${ ctx }/word/list.do">단어 목록에서 골라 담기</a>
	</div>

	<c:choose>
		<c:when test="${ empty bookList }">
			<div class="info">아직 단어집이 없습니다. 새 단어집을 만들거나 공개 단어집을 복사해 보세요.</div>
		</c:when>
		<c:otherwise>
			<table class="list">
				<tr>
					<th>단어집 이름</th>
					<th width="10%">단어 수</th>
					<th width="10%">공개</th>
					<th width="15%">만든 날짜</th>
					<th width="22%">시험</th>
				</tr>
				<c:forEach var="b" items="${ bookList }">
					<tr>
						<td>
							<a href="${ ctx }/wordbook/detail.do?bookNo=${ b.bookNo }"><c:out value="${ b.name }" /></a>
							<c:if test="${ b.copied }"><div class="muted">출처 : <c:out value="${ b.srcBookName }" /> (<c:out value="${ b.srcOwnerId }" />)</div></c:if>
						</td>
						<td>${ b.wordCount }</td>
						<td><span class="badge ${ b.publicBook ? 'public' : '' }">${ b.publicBook ? '공개' : '비공개' }</span></td>
						<td>${ b.regDate }</td>
						<td>
							<a href="${ ctx }/test/startForm.do?bookNo=${ b.bookNo }">시험</a> |
							<a href="${ ctx }/test/wrongList.do?bookNo=${ b.bookNo }">오답</a>
						</td>
					</tr>
				</c:forEach>
			</table>
		</c:otherwise>
	</c:choose>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
