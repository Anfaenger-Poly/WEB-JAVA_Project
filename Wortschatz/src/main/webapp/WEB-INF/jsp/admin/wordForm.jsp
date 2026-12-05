<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 등록(word 없음) / 수정(word 있음) 겸용 폼 --%>
<c:set var="editMode" value="${ not empty word and word.wordNo > 0 }" />
<c:set var="pageTitle" value="${ editMode ? '단어 수정' : '단어 등록' }" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>${ pageTitle }</h2>
	<%-- 등록 실패로 다시 보일 때는 입력값(param), 수정 화면에서는 단어 정보(word) --%>
	<c:set var="vWord" value="${ editMode ? word.word : param.word }" />
	<c:set var="vPos" value="${ editMode ? word.pos : param.pos }" />
	<c:set var="vMeaning" value="${ editMode ? word.meaning : param.meaning }" />
	<c:set var="vGrammar" value="${ editMode ? word.grammar : param.grammar }" />
	<c:set var="vExample" value="${ editMode ? word.example : param.example }" />

	<div class="box" style="max-width:760px;">
		<form action="${ ctx }/admin/word/${ editMode ? 'edit' : 'write' }.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<c:if test="${ editMode }"><input type="hidden" name="wordNo" value="${ word.wordNo }"></c:if>
			<table class="form">
				<tr>
					<th>단어</th>
					<td><input type="text" name="word" value="${ fn:escapeXml(vWord) }" maxlength="100" required></td>
				</tr>
				<tr>
					<th>품사</th>
					<td>
						<select name="pos">
							<option value="">미지정</option>
							<c:forEach var="p" items="${ applicationScope.posList }">
								<option value="${ p }" ${ vPos == p ? 'selected' : '' }>${ p }</option>
							</c:forEach>
						</select>
					</td>
				</tr>
				<tr>
					<th>뜻</th>
					<td><input type="text" name="meaning" class="wide" value="${ fn:escapeXml(vMeaning) }" maxlength="500" required>
						<div class="muted">여러 뜻은 쉼표(,)로 구분 (예 : 가다, 걷다). 쉼표 사이를 비워 둘 수 없습니다.</div></td>
				</tr>
				<tr>
					<th>문법 정보</th>
					<td><input type="text" name="grammar" class="wide" value="${ fn:escapeXml(vGrammar) }" maxlength="300">
						<div class="muted">예 : der, -e / ging, ist gegangen</div></td>
				</tr>
				<tr>
					<th>예문</th>
					<td><textarea name="example" class="wide" rows="3" maxlength="1000"><c:out value="${ vExample }" /></textarea></td>
				</tr>
			</table>
			<div class="actions">
				<button type="submit">${ editMode ? '수정' : '등록' }</button>
				<a href="${ ctx }/word/list.do">취소</a>
			</div>
		</form>
	</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
