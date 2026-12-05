<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="새 단어집" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>새 단어집 만들기</h2>
	<div class="box" style="max-width:700px;">
		<form action="${ ctx }/wordbook/create.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<%-- 단어 목록에서 골라 온 단어 (있으면 함께 담음) --%>
			<c:forEach var="no" items="${ paramValues.wordNo }">
				<input type="hidden" name="wordNo" value="${ fn:escapeXml(no) }">
			</c:forEach>
			<table class="form">
				<tr>
					<th>이름</th>
					<td><input type="text" name="name" class="wide" value="${ fn:escapeXml(param.name) }" maxlength="100" required></td>
				</tr>
				<tr>
					<th>설명 (선택)</th>
					<td><textarea name="description" class="wide" rows="3" maxlength="500"><c:out value="${ param.description }" /></textarea></td>
				</tr>
			</table>
			<c:if test="${ not empty paramValues.wordNo }">
				<p class="muted">고른 단어 ${ fn:length(paramValues.wordNo) }개를 함께 담습니다.</p>
			</c:if>
			<p class="muted">새 단어집은 비공개로 만들어집니다.</p>
			<div class="actions"><button type="submit">만들기</button></div>
		</form>
	</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
