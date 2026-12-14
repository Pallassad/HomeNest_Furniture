<%-- Form mở phiên tư vấn AI (F8 – Phạm Nhựt Gia Huy). Chỉ hiện khi AI dùng được; không thì servlet chuyển sang trang dự phòng. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/advisor.css?v=1" rel="stylesheet">
    <title><fmt:message key="ai.newTitle"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head">
            <h1><fmt:message key="ai.newTitle"/></h1>
            <p class="grey"><fmt:message key="ai.intro"/></p>
        </div>
        <c:if test="${mock}"><div class="alert alert-info" role="status"><span><fmt:message key="ai.mockBanner"/></span></div></c:if>
        <%@ include file="/WEB-INF/views/common/flash.jspf" %>
        <p class="small grey"><fmt:message key="ai.privacy"/></p>

        <form class="ai-new" method="post" action="${ctx}/account/advisor/new" data-once>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

            <div class="rv-field">
                <label for="aiGroup"><fmt:message key="ai.field.spaceGroup"/></label>
                <select id="aiGroup" name="spaceGroup" class="input ${empty errors.spaceGroup ? '' : 'is-invalid'}">
                    <c:forEach var="g" items="${['HOME','OFFICE','RESTAURANT']}">
                        <option value="${g}" ${form.spaceGroup == g ? 'selected' : ''}><fmt:message key="catalog.group.${g}"/></option>
                    </c:forEach>
                </select>
                <c:if test="${not empty errors.spaceGroup}"><p class="sum-err small"><c:out value="${errors.spaceGroup}"/></p></c:if>
            </div>
            <div class="ai-row">
                <div class="rv-field">
                    <label for="aiArea"><fmt:message key="ai.field.area"/></label>
                    <input id="aiArea" name="area" class="input ${empty errors.area ? '' : 'is-invalid'}" inputmode="numeric" maxlength="5" value="<c:out value='${form.area}'/>">
                    <c:if test="${not empty errors.area}"><p class="sum-err small"><c:out value="${errors.area}"/></p></c:if>
                </div>
                <div class="rv-field">
                    <label for="aiBudget"><fmt:message key="ai.field.budget"/></label>
                    <input id="aiBudget" name="budget" class="input ${empty errors.budget ? '' : 'is-invalid'}" inputmode="numeric" maxlength="14" value="<c:out value='${form.budget}'/>">
                    <c:if test="${not empty errors.budget}"><p class="sum-err small"><c:out value="${errors.budget}"/></p></c:if>
                </div>
            </div>
            <div class="ai-row">
                <div class="rv-field">
                    <label for="aiStyle"><fmt:message key="ai.field.style"/></label>
                    <select id="aiStyle" name="style" class="input ${empty errors.style ? '' : 'is-invalid'}">
                        <option value=""><fmt:message key="ai.style.any"/></option>
                        <c:forEach var="st" items="${styles}"><option value="<c:out value='${st}'/>" ${form.style == st ? 'selected' : ''}><c:out value="${st}"/></option></c:forEach>
                    </select>
                    <c:if test="${not empty errors.style}"><p class="sum-err small"><c:out value="${errors.style}"/></p></c:if>
                </div>
                <div class="rv-field">
                    <label for="aiPeople"><fmt:message key="ai.field.people"/></label>
                    <input id="aiPeople" name="people" class="input ${empty errors.people ? '' : 'is-invalid'}" inputmode="numeric" maxlength="3" value="<c:out value='${form.people}'/>">
                    <c:if test="${not empty errors.people}"><p class="sum-err small"><c:out value="${errors.people}"/></p></c:if>
                </div>
            </div>
            <div class="rv-field">
                <label for="aiQuestion"><fmt:message key="ai.field.question"/></label>
                <textarea id="aiQuestion" name="question" rows="4" maxlength="500" class="input ta ${empty errors.question ? '' : 'is-invalid'}"><c:out value="${form.question}"/></textarea>
                <c:if test="${not empty errors.question}"><p class="sum-err small"><c:out value="${errors.question}"/></p></c:if>
            </div>
            <div class="rv-actions">
                <button type="submit" class="btn btn-ink"><fmt:message key="ai.start"/></button>
                <a class="btn btn-line" href="${ctx}/account/advisor"><fmt:message key="common.cancel"/></a>
            </div>
        </form>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/advisor.js?v=2"></script>
</body>
</html>
