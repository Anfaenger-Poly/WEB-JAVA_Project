<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="문의 상세" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>문의 상세</h2>
	<div class="box">
		<table class="form">
			<tr><th>요청 단어</th><td><c:out value="${ inquiry.word }" /></td></tr>
			<tr><th>품사</th><td><c:out value="${ inquiry.pos }" /></td></tr>
			<tr><th>뜻</th><td><c:out value="${ inquiry.meaning }" /></td></tr>
			<tr><th>요청 사유</th><td style="white-space: pre-wrap;"><c:out value="${ inquiry.reason }" /></td></tr>
			<tr><th>처리 상태</th><td><span class="badge ${ inquiry.status }">${ inquiry.statusName }</span></td></tr>
			<tr><th>접수일</th><td>${ inquiry.regDate }</td></tr>
			<tr><th>처리일</th><td>${ inquiry.processedAt }</td></tr>
			<tr><th>관리자 답변</th><td style="white-space: pre-wrap;"><c:out value="${ inquiry.answer }" /></td></tr>
			<c:if test="${ not empty inquiry.wordNo }">
				<tr><th>등록된 단어</th><td><a href="${ ctx }/word/detail.do?wordNo=${ inquiry.wordNo }">단어 보기</a></td></tr>
			</c:if>
		</table>
		<c:if test="${ inquiry.status == 'RECEIVED' }">
			<form class="actions" action="${ ctx }/inquiry/cancel.do" method="post"
			      onsubmit="return confirm('문의를 취소(삭제)하시겠습니까?')">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="inqNo" value="${ inquiry.inqNo }">
				<button type="submit" class="danger">문의 취소</button>
			</form>
		</c:if>
	</div>
	<p><a href="${ ctx }/inquiry/list.do">목록으로</a></p>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
