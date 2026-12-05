<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="임시 비밀번호" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>임시 비밀번호</h2>
	<div class="box">
		<p>아래 값은 <b>다시 볼 수 없습니다.</b> 지금 바로 로그인하여 새 비밀번호로 변경하세요. (발급 후 1일 뒤 만료)</p>
		<div class="secret"><c:out value="${ tempPassword }" /></div>
		<p class="muted">기존 비밀번호가 기억나면 기존 비밀번호로도 로그인할 수 있습니다.</p>
	</div>
	<a class="btn" href="${ ctx }/login.do">로그인하기</a>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
