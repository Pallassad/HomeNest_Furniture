<%-- Form thêm / sửa nhà cung cấp (F3 – Nguyễn Văn Đăng). Ô trạng thái chỉ ADMIN đổi được. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <c:set var="isEdit" value="${not empty editing}"/>
    <title><fmt:message key="${isEdit ? 'supplier.form.editTitle' : 'supplier.form.addTitle'}"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.suppliers" var="crumb"/>
<c:set var="crumbHref" value="/admin/suppliers"/>
<fmt:message key="${isEdit ? 'showroom.form.crumbEdit' : 'showroom.form.crumbAdd'}" var="crumbSub"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1><c:choose><c:when test="${isEdit}"><c:out value="${editing.name}"/></c:when><c:otherwise><fmt:message key="supplier.admin.add"/></c:otherwise></c:choose></h1>
                    <c:if test="${isEdit}"><p><fmt:message key="supplier.form.receiptCount"><fmt:param value="${receiptCount}"/></fmt:message></p></c:if>
                </div>
                <div class="ph-act">
                    <c:if test="${isEdit}"><a class="btn" href="${ctx}/admin/stock-receipts?supplierId=${editing.id}"><svg class="ic"><use href="#i-warehouse"/></svg><fmt:message key="supplier.admin.viewReceipts"/></a></c:if>
                    <a class="btn" href="${ctx}/admin/suppliers"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="showroom.form.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/suppliers/${isEdit ? 'update' : 'create'}" method="post" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}"><input type="hidden" name="id" value="${editing.id}"></c:if>

                <section class="set">
                    <div><h3><fmt:message key="supplier.form.info"/></h3><p><fmt:message key="supplier.form.infoNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <label for="name"><fmt:message key="supplier.form.name"/></label>
                            <input type="text" id="name" name="name" maxlength="150" class="inp ${not empty errors.name ? 'is-invalid' : ''}" value="<c:out value='${form.name}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.name}"/></span>
                        </div>
                        <div class="fld full">
                            <label for="address"><fmt:message key="supplier.address"/></label>
                            <input type="text" id="address" name="address" maxlength="255" class="inp ${not empty errors.address ? 'is-invalid' : ''}" value="<c:out value='${form.address}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.address}"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="supplier.contact"/></h3><p><fmt:message key="supplier.form.contactNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <label for="contactName"><fmt:message key="supplier.form.contactName"/></label>
                            <input type="text" id="contactName" name="contactName" maxlength="100" class="inp ${not empty errors.contactName ? 'is-invalid' : ''}" value="<c:out value='${form.contactName}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.contactName}"/></span>
                        </div>
                        <div class="fld">
                            <label for="phone"><fmt:message key="showroom.phone"/></label>
                            <input type="tel" id="phone" name="phone" maxlength="15" inputmode="tel" class="inp ${not empty errors.phone ? 'is-invalid' : ''}" value="<c:out value='${form.phone}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.phone}"/></span>
                        </div>
                        <div class="fld">
                            <label for="email">Email</label>
                            <input type="email" id="email" name="email" maxlength="255" class="inp ${not empty errors.email ? 'is-invalid' : ''}" value="<c:out value='${form.email}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.email}"/></span>
                        </div>
                        <c:if test="${sessionScope.currentUser.admin}">
                            <div class="fld">
                                <label for="status"><fmt:message key="common.status"/></label>
                                <select id="status" name="status" class="inp">
                                    <c:forEach var="st" items="${['ACTIVE','HIDDEN']}"><option value="${st}" ${form.status == st ? 'selected' : ''}><fmt:message key="supplier.status.${st}"/></option></c:forEach>
                                </select>
                                <span class="hint"><fmt:message key="supplier.form.statusHint"/></span>
                            </div>
                        </c:if>
                    </div>
                </section>

                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/suppliers"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="${isEdit ? 'showroom.form.save' : 'supplier.admin.add'}"/></button>
                </div>
            </form>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
