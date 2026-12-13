<%-- Tạo yêu cầu báo giá thủ công (F9 – Nguyễn Ngọc Tường Vy, STAFF + ADMIN): khách gọi điện hoặc nói trực tiếp. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><fmt:message key="quotes.admin.new"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="quotes.admin.crumb" var="crumb"/>
<c:set var="crumbHref" value="/admin/quotes"/>
<fmt:message key="quotes.admin.new" var="crumbSub"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div><h1><fmt:message key="quotes.admin.new"/></h1><p><fmt:message key="quotes.admin.newIntro"/></p></div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/quotes"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="appt.admin.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/quotes/create" method="post" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <section class="set">
                    <div><h3><fmt:message key="quotes.admin.editInfo"/></h3></div>
                    <div class="form">
                        <c:set var="fieldCls" value="fld"/>
                        <c:set var="inpCls" value="inp"/>
                        <%@ include file="/WEB-INF/views/quote/_fields.jspf" %>
                    </div>
                </section>
                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/quotes"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="quotes.submit"/></button>
                </div>
            </form>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
