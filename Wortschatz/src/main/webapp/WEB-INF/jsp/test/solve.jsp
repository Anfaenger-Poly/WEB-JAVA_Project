<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="시험" />
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
	<h2><c:out value="${ test.bookName }" /> - ${ test.testTypeName } 시험</h2>

	<c:choose>
		<c:when test="${ test.status != 'IN_PROGRESS' }">
			<div class="error">종료(${ test.endReasonName })된 시험입니다. 다시 시작해 주세요.</div>
		</c:when>
		<c:otherwise>
			<p class="muted">시작 ${ test.startAt } · ${ test.questionCount }문항 · 고른 답은 자동 저장되며, 2시간 안에 제출해야 합니다.</p>

			<%-- 정답 정보는 이 화면(HTML)에 포함되지 않음 --%>
			<form id="testForm" action="${ ctx }/test/submit.do" method="post">
				<input type="hidden" name="csrfToken" value="${ csrf }">
				<input type="hidden" name="testNo" value="${ test.testNo }">

				<c:forEach var="q" items="${ questions }">
					<div class="question">
						<div class="muted">${ q.questionNo }. ${ q.directionName }</div>
						<div class="q"><c:out value="${ q.question }" /></div>
						<c:forEach var="choice" items="${ q.choices }" varStatus="st">
							<label>
								<input type="radio" name="q${ q.questionNo }" value="${ st.count }"
								       data-q="${ q.questionNo }" ${ q.selectedIdx == st.count ? 'checked' : '' }>
								${ st.count }) <c:out value="${ choice }" />
							</label>
						</c:forEach>
					</div>
				</c:forEach>

				<div class="actions"><button type="submit">제출</button></div>
			</form>

			<script>
				(function () {
					const form = document.getElementById('testForm');
					const token = form.querySelector('[name=csrfToken]').value;
					const testNo = form.querySelector('[name=testNo]').value;
					const total = ${ test.questionCount };

					// 선택값 임시 저장 (제출 전까지 바꿀 수 있음)
					form.querySelectorAll('input[type=radio]').forEach(function (radio) {
						radio.addEventListener('change', function () {
							const body = new URLSearchParams({ csrfToken: token, testNo: testNo,
								questionNo: radio.dataset.q, selected: radio.value });
							fetch('${ ctx }/test/saveAnswer.do', { method: 'POST', body: body })
								.then(function (res) { if (!res.ok) { alert('시험이 종료되어 답을 저장하지 못했습니다.'); } });
						});
					});

					// 답하지 않은 문항이 있으면 제출 불가
					form.addEventListener('submit', function (e) {
						const answered = form.querySelectorAll('input[type=radio]:checked').length;
						if (answered < total) {
							e.preventDefault();
							alert('답하지 않은 문항이 ' + (total - answered) + '개 있습니다.');
							return;
						}
						if (!confirm('제출하면 채점되며 다시 풀 수 없습니다. 제출할까요?')) {
							e.preventDefault();
						}
					});
				})();
			</script>
		</c:otherwise>
	</c:choose>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
