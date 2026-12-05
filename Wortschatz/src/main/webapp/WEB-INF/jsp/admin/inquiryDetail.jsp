<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="단어 추가 문의 상세" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>단어 추가 문의 상세</h2>
	<div class="box">
		<table class="form">
			<tr><th>회원 아이디</th><td><c:out value="${ inquiry.memberId }" /></td></tr>
			<tr><th>요청 단어</th><td><c:out value="${ inquiry.word }" /></td></tr>
			<tr><th>품사</th><td><c:out value="${ inquiry.pos }" /></td></tr>
			<tr><th>뜻</th><td><c:out value="${ inquiry.meaning }" /></td></tr>
			<tr><th>요청 사유</th><td style="white-space: pre-wrap;"><c:out value="${ inquiry.reason }" /></td></tr>
			<tr><th>상태</th><td><span class="badge ${ inquiry.status }">${ inquiry.statusName }</span></td></tr>
			<tr><th>접수일</th><td>${ inquiry.regDate }</td></tr>
			<tr><th>처리 관리자</th><td><c:out value="${ inquiry.adminId }" /></td></tr>
			<tr><th>처리일</th><td>${ inquiry.processedAt }</td></tr>
			<tr><th>답변</th><td style="white-space: pre-wrap;"><c:out value="${ inquiry.answer }" /></td></tr>
			<c:if test="${ not empty inquiry.wordNo }">
				<tr><th>연결된 단어</th><td><a href="${ ctx }/word/detail.do?wordNo=${ inquiry.wordNo }">단어 #${ inquiry.wordNo }</a></td></tr>
			</c:if>
		</table>
	</div>

	<c:if test="${ inquiry.status == 'RECEIVED' }">
		<form action="${ ctx }/admin/inquiry/process.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<input type="hidden" name="inqNo" value="${ inquiry.inqNo }">
			<input type="hidden" name="action" value="start">
			<button type="submit">처리 시작</button>
		</form>
	</c:if>

	<c:if test="${ inquiry.status == 'PROCESSING' }">
		<h3>① 새 단어로 등록하고 완료</h3>
		<div class="box">
			<form action="${ ctx }/admin/inquiry/process.do" method="post">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="inqNo" value="${ inquiry.inqNo }">
				<input type="hidden" name="action" value="register">
				<table class="form">
					<tr><th>단어</th><td><input type="text" name="word" value="${ fn:escapeXml(inquiry.word) }" maxlength="100" required>
						<span class="muted">표기는 요청 단어와 같아야 합니다</span></td></tr>
					<tr><th>품사</th><td>
						<select name="pos">
							<option value="">미지정</option>
							<c:forEach var="p" items="${ applicationScope.posList }">
								<option value="${ p }" ${ inquiry.pos == p ? 'selected' : '' }>${ p }</option>
							</c:forEach>
						</select></td></tr>
					<tr><th>뜻</th><td><input type="text" name="meaning" class="wide" value="${ fn:escapeXml(inquiry.meaning) }" maxlength="500" required></td></tr>
					<tr><th>문법 정보</th><td><input type="text" name="grammar" class="wide" maxlength="300"></td></tr>
					<tr><th>예문</th><td><input type="text" name="example" class="wide" maxlength="1000"></td></tr>
					<tr><th>회원에게 답변</th><td><input type="text" name="answer" class="wide" value="요청하신 단어를 등록했습니다." maxlength="1000"></td></tr>
				</table>
				<div class="actions"><button type="submit">등록 후 완료</button></div>
			</form>
		</div>

		<h3>② 이미 있는 단어에 연결하고 완료</h3>
		<div class="box">
			<form class="actions" action="${ ctx }/admin/inquiry/process.do" method="post" style="margin:0;">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="inqNo" value="${ inquiry.inqNo }">
				<input type="hidden" name="action" value="link">
				단어 번호 <input type="number" name="wordNo" min="1" required style="width:100px;">
				<input type="text" name="answer" value="이미 등록된 단어입니다. 단어 목록에서 확인해 주세요." maxlength="1000" style="width:50%;">
				<button type="submit">연결 후 완료</button>
			</form>
			<p class="muted">단어 상세 화면 주소의 wordNo 값이 단어 번호입니다. 품사는 달라도 되지만 표기는 같아야 합니다.</p>
		</div>

		<h3>③ 반려</h3>
		<div class="box">
			<form class="actions" action="${ ctx }/admin/inquiry/process.do" method="post" style="margin:0;">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="inqNo" value="${ inquiry.inqNo }">
				<input type="hidden" name="action" value="reject">
				<input type="text" name="answer" placeholder="반려 사유" maxlength="1000" style="width:70%;" required>
				<button type="submit" class="danger">반려</button>
			</form>
		</div>
	</c:if>
	<p><a href="${ ctx }/admin/inquiry/list.do">목록으로</a></p>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
