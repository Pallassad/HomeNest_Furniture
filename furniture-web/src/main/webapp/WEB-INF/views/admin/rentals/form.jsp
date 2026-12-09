<%-- Form lập hợp đồng thuê (Nguyễn Sĩ Minh Nhật). Nhân viên lập cho khách đã có tài khoản (tại cửa hàng / qua điện thoại).
     Tối đa 5 dòng SKU; SKU trùng được gộp; tiền thuê, cọc, phí giao do RentalService tính. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="rental.admin.add"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.rentals" var="crumb"/>
<c:set var="crumbHref" value="/admin/rentals"/>
<fmt:message key="showroom.form.crumbAdd" var="crumbSub"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div><h1><fmt:message key="rental.admin.add"/></h1><p><fmt:message key="rental.form.intro"/></p></div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/rentals"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="showroom.form.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/rentals/create" method="post" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                <section class="set">
                    <div><h3><fmt:message key="order.customer"/></h3><p><fmt:message key="rental.form.customerNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <label for="customer"><fmt:message key="rental.form.customer"/></label>
                            <input type="text" id="customer" name="customer" maxlength="255" class="inp ${not empty errors.customer ? 'is-invalid' : ''}" value="<c:out value='${form.customer}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.customer}"/></span>
                        </div>
                        <div class="fld">
                            <label for="receiverName"><fmt:message key="order.receiver"/></label>
                            <input type="text" id="receiverName" name="receiverName" maxlength="100" class="inp ${not empty errors.receiverName ? 'is-invalid' : ''}" value="<c:out value='${form.receiverName}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.receiverName}"/></span>
                        </div>
                        <div class="fld">
                            <label for="receiverPhone"><fmt:message key="showroom.phone"/></label>
                            <input type="tel" id="receiverPhone" name="receiverPhone" maxlength="15" inputmode="tel" class="inp ${not empty errors.receiverPhone ? 'is-invalid' : ''}" value="<c:out value='${form.receiverPhone}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.receiverPhone}"/></span>
                        </div>
                        <div class="fld">
                            <label for="province"><fmt:message key="order.province"/></label>
                            <select id="province" name="province" class="inp ${not empty errors.province ? 'is-invalid' : ''}">
                                <option value=""><fmt:message key="rental.form.pickProvince"/></option>
                                <c:forEach var="p" items="${provinces}"><option value="<c:out value='${p}'/>" ${form.province == p ? 'selected' : ''}><c:out value="${p}"/></option></c:forEach>
                            </select>
                            <span class="invalid-feedback"><c:out value="${errors.province}"/></span>
                        </div>
                        <div class="fld full">
                            <label for="address"><fmt:message key="order.address"/></label>
                            <input type="text" id="address" name="address" maxlength="500" class="inp ${not empty errors.address ? 'is-invalid' : ''}" value="<c:out value='${form.address}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.address}"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="rental.period"/></h3><p><fmt:message key="rental.form.periodNote"/></p></div>
                    <div class="form">
                        <div class="fld">
                            <label for="startDate"><fmt:message key="rental.startDate"/></label>
                            <input type="date" id="startDate" name="startDate" class="inp ${not empty errors.startDate ? 'is-invalid' : ''}" value="<c:out value='${form.startDate}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.startDate}"/></span>
                        </div>
                        <div class="fld">
                            <label for="months"><fmt:message key="rental.months"/></label>
                            <input type="number" id="months" name="months" min="1" max="36" class="inp num ${not empty errors.months ? 'is-invalid' : ''}" value="<c:out value='${form.months}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.months}"/></span>
                        </div>
                        <div class="fld full">
                            <label for="note"><fmt:message key="receipt.note"/></label>
                            <textarea id="note" name="note" maxlength="500" rows="2" class="inp ${not empty errors.note ? 'is-invalid' : ''}"><c:out value="${form.note}"/></textarea>
                            <span class="invalid-feedback"><c:out value="${errors.note}"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="order.items"/></h3><p><fmt:message key="rental.form.linesNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <table class="tbl inv-lines">
                                <thead><tr><th>SKU</th><th class="qty"><fmt:message key="receipt.qty"/></th></tr></thead>
                                <tbody>
                                <c:forEach var="l" items="${form.lines}" varStatus="st">
                                    <tr>
                                        <td><input type="text" name="sku" maxlength="50" class="inp mono" style="text-transform:uppercase" aria-label="SKU ${st.count}" value="<c:out value='${l.sku}'/>"></td>
                                        <td class="qty"><input type="number" name="qty" min="1" max="99" class="inp num" aria-label="<fmt:message key='receipt.qty'/>&#32;${st.count}" value="<c:out value='${empty l.qty ? 1 : l.qty}'/>"></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                            <span class="hint"><fmt:message key="rental.form.skuHint"/>&#32;<a class="u" href="${ctx}/admin/rentals/items" target="_blank" rel="noopener"><fmt:message key="rental.items.title"/></a></span>
                        </div>
                    </div>
                </section>

                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/rentals"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="rental.admin.add"/></button>
                </div>
            </form>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
