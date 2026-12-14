<%-- Form thêm / sửa loại đồ trong khung giá (F13 – Phạm Nhựt Gia Huy). Chỉ ADMIN vào được. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/tradein.css?v=1" rel="stylesheet">
    <title><fmt:message key="tradein.prices.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="tradein.prices.title" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <c:set var="isEdit" value="${not empty editing}"/>
            <div class="ph">
                <div><h1><fmt:message key="${isEdit ? 'tradein.prices.edit' : 'tradein.prices.add'}"/></h1></div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/trade-ins/prices"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="appt.admin.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/trade-ins/prices/save" method="post" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}"><input type="hidden" name="id" value="${editing.id}"></c:if>
                <section class="set">
                    <div><h3><fmt:message key="tradein.prices.title"/></h3></div>
                    <div class="form">
                        <div class="fld">
                            <label for="code"><fmt:message key="tradein.prices.code"/></label>
                            <input type="text" id="code" name="code" maxlength="20" class="inp mono ${not empty errors.code ? 'is-invalid' : ''}" style="text-transform:uppercase" value="<c:out value='${form.code}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.code}"/></span>
                        </div>
                        <div class="fld">
                            <label for="name"><fmt:message key="tradein.prices.name"/></label>
                            <input type="text" id="name" name="name" maxlength="100" class="inp ${not empty errors.name ? 'is-invalid' : ''}" value="<c:out value='${form.name}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.name}"/></span>
                        </div>
                        <c:forEach var="g" items="${['A','B','C','D']}">
                            <c:set var="fld" value="price${g}"/>
                            <div class="fld">
                                <label for="${fld}"><fmt:message key="tradein.grade.${g}"/> (₫)</label>
                                <input type="text" id="${fld}" name="${fld}" inputmode="numeric" maxlength="16" class="inp num ${not empty errors[fld] ? 'is-invalid' : ''}" value="<c:out value='${form[fld]}'/>">
                                <span class="invalid-feedback"><c:out value="${errors[fld]}"/></span>
                            </div>
                        </c:forEach>
                        <div class="fld">
                            <label for="sortOrder"><fmt:message key="tradein.prices.sortOrder"/></label>
                            <input type="text" id="sortOrder" name="sortOrder" inputmode="numeric" maxlength="3" class="inp num ${not empty errors.sortOrder ? 'is-invalid' : ''}" value="<c:out value='${form.sortOrder}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.sortOrder}"/></span>
                        </div>
                        <div class="fld">
                            <label><input type="checkbox" name="active" ${form.active ? 'checked' : ''}> <fmt:message key="tradein.prices.active"/></label>
                        </div>
                    </div>
                </section>
                <div class="form-foot">
                    <a class="btn" href="${ctx}/admin/trade-ins/prices"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="tradein.prices.save"/></button>
                </div>
            </form>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
<script src="${ctx}/assets/js/tradein.js?v=1"></script>
</body>
</html>
