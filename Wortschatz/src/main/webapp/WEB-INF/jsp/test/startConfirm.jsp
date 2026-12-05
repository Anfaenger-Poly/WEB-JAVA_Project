<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="문항 수 확인" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>문항 수 확인</h2>
	<div class="box" style="max-width:640px;">
		<p>요청한 문항 수는 <b>${ count }</b>개이지만, 단어 수나 보기가 부족하여 <b>${ reducedCount }</b>개만 출제할 수 있습니다.</p>
		<p><b>${ reducedCount }</b>문항으로 시작할까요?</p>
		<form class="actions" action="${ ctx }/test/start.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<input type="hidden" name="bookNo" value="${ book.bookNo }">
			<input type="hidden" name="type" value="${ type }">
			<input type="hidden" name="count" value="${ count }">
			<input type="hidden" name="confirmedCount" value="${ reducedCount }">
			<button type="submit">${ reducedCount }문항으로 시작</button>
			<a class="btn light" href="${ ctx }/test/startForm.do?bookNo=${ book.bookNo }&type=${ type }">취소</a>
		</form>
	</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
