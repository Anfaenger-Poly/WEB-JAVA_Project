<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="단어 일괄 등록" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>단어 일괄 등록 (CSV)</h2>

	<c:if test="${ not empty result }">
		<div class="flash">등록 성공 ${ result.successCount }건, 건너뜀 ${ fn:length(result.skipped) }건</div>
		<c:if test="${ not empty result.skipped }">
			<div class="box">
				<b>건너뛴 행</b>
				<ul>
					<c:forEach var="s" items="${ result.skipped }"><li><c:out value="${ s }" /></li></c:forEach>
				</ul>
			</div>
		</c:if>
	</c:if>

	<div class="box">
		<ul class="muted">
			<li>UTF-8 인코딩(BOM 허용), 최대 5MB, 헤더 제외 5,000행까지</li>
			<li>첫 줄(헤더) : <code>단어,품사,뜻,문법 정보,예문</code></li>
			<li>쉼표가 들어 있는 값(여러 뜻 등)은 큰따옴표로 감쌉니다. 예 : <code>gehen,동사,"가다, 걷다","ging, ist gegangen",Ich gehe.</code></li>
			<li>필수값 누락, 뜻 형식 오류, 이미 있는 단어, 파일 안 중복 행은 건너뛰고 나머지만 등록합니다.</li>
		</ul>
		<form action="${ ctx }/admin/word/upload.do" method="post" enctype="multipart/form-data">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<input type="file" name="csvFile" accept=".csv,text/csv" required>
			<button type="submit">업로드</button>
		</form>
	</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
