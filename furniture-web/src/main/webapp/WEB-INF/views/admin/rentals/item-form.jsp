<%-- Form giá thuê 1 biến thể (Nguyễn Sĩ Minh Nhật). Chỉ ADMIN. SKU chỉ nhập khi thêm.
     Đổi "Số món cho thuê" thì số món còn trong kho đổi theo (không được thấp hơn số đang cho thuê). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <c:set var="isEdit" value="${not empty editing}"/>
    <title><fmt:message key="${isEdit ? 'rental.items.editTitle' : 'rental.items.add'}"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="rental.items.title" var="crumb"/>
<c:set var="crumbHref" value="/admin/rentals/items"/>
<fmt:message key="${isEdit ? 'showroom.form.crumbEdit' : 'showroom.form.crumbAdd'}" var="crumbSub"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1><c:choose><c:when test="${isEdit}"><c:out value="${editing.variant.product.name}"/></c:when><c:otherwise><fmt:message key="rental.items.add"/></c:otherwise></c:choose></h1>
                    <c:if test="${isEdit}"><p><fmt:message key="rental.items.stockInfo"><fmt:param value="${editing.availableQty}"/><fmt:param value="${editing.totalQty}"/></fmt:message></p></c:if>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/rentals/items"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="showroom.form.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/rentals/items/${isEdit ? 'update' : 'create'}" method="post" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}"><input type="hidden" name="id" value="${editing.id}"></c:if>

                <section class="set">
                    <div><h3><fmt:message key="rental.items.price"/></h3><p><fmt:message key="rental.items.priceNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <label for="sku">SKU</label>
                            <input type="text" id="sku" name="sku" maxlength="50" class="inp mono ${not empty errors.sku ? 'is-invalid' : ''}" style="text-transform:uppercase" value="<c:out value='${form.sku}'/>" ${isEdit ? 'readonly' : ''}>
                            <span class="invalid-feedback"><c:out value="${errors.sku}"/></span>
                            <c:if test="${not isEdit}"><span class="hint"><fmt:message key="rental.items.skuHint"/></span></c:if>
                        </div>
                        <div class="fld">
                            <label for="monthlyPrice"><fmt:message key="rental.monthlyPrice"/></label>
                            <input type="text" id="monthlyPrice" name="monthlyPrice" inputmode="numeric" maxlength="20" class="inp num ${not empty errors.monthlyPrice ? 'is-invalid' : ''}" value="<c:out value='${form.monthlyPrice}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.monthlyPrice}"/></span>
                        </div>
                        <div class="fld">
                            <label for="deposit"><fmt:message key="rental.deposit"/></label>
                            <input type="text" id="deposit" name="deposit" inputmode="numeric" maxlength="20" class="inp num ${not empty errors.deposit ? 'is-invalid' : ''}" value="<c:out value='${form.deposit}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.deposit}"/></span>
                        </div>
                        <div class="fld">
                            <label for="minMonths"><fmt:message key="rental.minMonths"/></label>
                            <input type="number" id="minMonths" name="minMonths" min="1" max="36" class="inp num ${not empty errors.minMonths ? 'is-invalid' : ''}" value="<c:out value='${form.minMonths}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.minMonths}"/></span>
                        </div>
                        <div class="fld">
                            <label for="totalQty"><fmt:message key="rental.totalQty"/></label>
                            <input type="number" id="totalQty" name="totalQty" min="0" class="inp num ${not empty errors.totalQty ? 'is-invalid' : ''}" value="<c:out value='${form.totalQty}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.totalQty}"/></span>
                            <span class="hint"><fmt:message key="rental.items.totalHint"/></span>
                        </div>
                        <div class="fld full">
                            <label class="check"><input type="checkbox" name="active" value="1" ${form.active ? 'checked' : ''}> <fmt:message key="rental.items.active"/></label>
                        </div>
                    </div>
                </section>

                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/rentals/items"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="${isEdit ? 'showroom.form.save' : 'rental.items.add'}"/></button>
                </div>
            </form>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
