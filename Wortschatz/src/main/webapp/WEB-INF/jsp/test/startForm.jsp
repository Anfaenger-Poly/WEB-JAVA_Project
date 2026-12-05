<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="시험 시작" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>${ type == 'WRONG' ? '오답 다시 풀기' : '단어시험' } - <c:out value="${ book.name }" /></h2>
	<div class="box" style="max-width:640px;">
		<c:choose>
			<c:when test="${ available == 0 }">
				<div class="error">
					<c:choose>
						<c:when test="${ type == 'WRONG' }">오답 목록이 비어 있거나 보기를 만들 수 없어 시험을 시작할 수 없습니다.</c:when>
						<c:otherwise>단어집이 비어 있거나 보기를 만들 수 없어 시험을 시작할 수 없습니다. (보기 4개를 만들려면 공용 단어가 충분해야 합니다)</c:otherwise>
					</c:choose>
				</div>
			</c:when>
			<c:otherwise>
				<p>4지선다 객관식입니다. 문항마다 '독일어 → 뜻' 또는 '뜻 → 독일어'로 무작위 출제됩니다.</p>
				<p class="muted">출제 가능한 문항 : ${ available }개 · 시작 후 2시간 안에 제출해야 합니다.
					같은 단어집에서 새로 시작하면 진행 중이던 시험은 종료됩니다.</p>
				<form action="${ ctx }/test/start.do" method="post">
					<input type="hidden" name="csrfToken" value="${ csrf }">
					<input type="hidden" name="bookNo" value="${ book.bookNo }">
					<input type="hidden" name="type" value="${ type }">
					문항 수 <input type="number" name="count" value="${ defaultCount }" min="1" step="1" required style="width:90px;">
					<button type="submit">시작</button>
				</form>
			</c:otherwise>
		</c:choose>
	</div>
	<p><a href="${ ctx }/wordbook/detail.do?bookNo=${ book.bookNo }">단어집으로</a></p>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
