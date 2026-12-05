<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="단어 추가 문의" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2>단어 추가 문의</h2>
	<p class="muted">공용 단어 목록에 없는 단어의 추가를 관리자에게 요청합니다. 등록한 문의는 수정할 수 없고, '접수' 상태일 때만 취소할 수 있습니다.</p>
	<div class="box" style="max-width:700px;">
		<form action="${ ctx }/inquiry/write.do" method="post">
			<input type="hidden" name="csrfToken" value="${ csrf }">
			<table class="form">
				<tr>
					<th>독일어 단어</th>
					<td><input type="text" name="word" value="${ fn:escapeXml(param.word) }" maxlength="100" required></td>
				</tr>
				<tr>
					<th>품사 (선택)</th>
					<td>
						<select name="pos">
							<option value="">미지정</option>
							<c:forEach var="p" items="${ applicationScope.posList }">
								<option value="${ p }" ${ param.pos == p ? 'selected' : '' }>${ p }</option>
							</c:forEach>
						</select>
					</td>
				</tr>
				<tr>
					<th>뜻 (선택)</th>
					<td><input type="text" name="meaning" class="wide" value="${ fn:escapeXml(param.meaning) }" maxlength="500"></td>
				</tr>
				<tr>
					<th>요청 사유·예문 (선택)</th>
					<td><textarea name="reason" class="wide" rows="4" maxlength="1000"><c:out value="${ param.reason }" /></textarea></td>
				</tr>
			</table>
			<div class="actions"><button type="submit">문의 등록</button></div>
		</form>
	</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
