<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="비밀번호 문의 접수" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>비밀번호 문의 접수</h2>
	<%-- 입력값 일치 여부·중복·잠금과 상관없이 항상 같은 안내 (가입·접수 여부를 드러내지 않음) --%>
	<div class="box">
		<p>입력하신 정보가 가입 정보와 일치하면 문의가 접수됩니다. 아래 조회용 문의번호는 <b>지금 한 번만</b> 보여 드립니다. 꼭 적어 두세요.</p>
		<div class="secret"><c:out value="${ lookupNo }" /></div>
		<p class="muted">관리자가 처리를 시작하면 '답변 조회'에서 아이디, 이름, 이 번호로 결과를 확인할 수 있습니다.</p>
	</div>
	<a class="btn light" href="${ ctx }/pwdInquiry/form.do">답변 조회 화면으로</a>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
