<%-- Form thêm / sửa vùng giao hàng (F7 – Nguyễn Sĩ Minh Nhật). Chỉ ADMIN.
     Tick tỉnh đang thuộc vùng khác thì tỉnh đó được chuyển sang vùng này. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <c:set var="isEdit" value="${not empty editing}"/>
    <title><fmt:message key="${isEdit ? 'shipping.form.editTitle' : 'shipping.admin.add'}"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.shipping" var="crumb"/>
<c:set var="crumbHref" value="/admin/shipping"/>
<fmt:message key="${isEdit ? 'showroom.form.crumbEdit' : 'showroom.form.crumbAdd'}" var="crumbSub"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div><h1><c:choose><c:when test="${isEdit}"><c:out value="${editing.name}"/></c:when><c:otherwise><fmt:message key="shipping.admin.add"/></c:otherwise></c:choose></h1></div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/shipping"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="showroom.form.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/shipping/${isEdit ? 'update' : 'create'}" method="post" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}"><input type="hidden" name="id" value="${editing.id}"></c:if>

                <section class="set">
                    <div><h3><fmt:message key="shipping.form.info"/></h3><p><fmt:message key="shipping.form.infoNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <label for="name"><fmt:message key="shipping.form.name"/></label>
                            <input type="text" id="name" name="name" maxlength="100" class="inp ${not empty errors.name ? 'is-invalid' : ''}" value="<c:out value='${form.name}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.name}"/></span>
                        </div>
                        <div class="fld">
                            <label for="fee"><fmt:message key="shipping.fee"/></label>
                            <input type="text" id="fee" name="fee" inputmode="numeric" maxlength="20" class="inp num ${not empty errors.fee ? 'is-invalid' : ''}" value="<c:out value='${form.fee}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.fee}"/></span>
                        </div>
                        <div class="fld">
                            <label for="freeShipMin"><fmt:message key="shipping.freeShipMin"/></label>
                            <input type="text" id="freeShipMin" name="freeShipMin" inputmode="numeric" maxlength="20" class="inp num ${not empty errors.freeShipMin ? 'is-invalid' : ''}" value="<c:out value='${form.freeShipMin}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.freeShipMin}"/></span>
                            <span class="hint"><fmt:message key="shipping.form.freeHint"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="shipping.provinces"/></h3><p><fmt:message key="shipping.form.provincesNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <c:if test="${not empty errors.provinces}"><div class="alert alert-danger" role="alert"><span><c:out value="${errors.provinces}"/></span></div></c:if>
                            <div class="inv-checks">
                                <c:forEach var="p" items="${allProvinces}">
                                    <c:set var="owner" value="${provinceZones[p]}"/>
                                    <label><input type="checkbox" name="province" value="<c:out value='${p}'/>" ${form.provinces.contains(p) ? 'checked' : ''}>
                                        <c:out value="${p}"/><c:if test="${not empty owner and owner != editing.name}"><span class="muted">&#32;(<c:out value="${owner}"/>)</span></c:if></label>
                                </c:forEach>
                            </div>
                        </div>
                    </div>
                </section>

                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/shipping"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="${isEdit ? 'showroom.form.save' : 'shipping.admin.add'}"/></button>
                </div>
            </form>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
