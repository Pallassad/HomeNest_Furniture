<%-- Lập / sửa phiếu nhập nháp (F4 – Nguyễn Văn Đăng). Chỉ chọn được nhà cung cấp và biến thể đang hoạt động.
     Các dòng gửi lên dạng mảng variantId[], qty[], unitCost[]; thêm / bớt dòng và tính tổng bằng stock-receipt.js.
     Lỗi của dòng thứ i nằm ở ${errors['line' += i]}. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <c:set var="isEdit" value="${not empty editing}"/>
    <title><fmt:message key="${isEdit ? 'receipt.form.editTitle' : 'receipt.form.addTitle'}"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="receipt.crumb" var="crumb"/>
<c:set var="crumbHref" value="/admin/stock-receipts"/>
<c:choose>
    <c:when test="${isEdit}"><c:set var="crumbSub" value="${editing.code}"/></c:when>
    <c:otherwise><fmt:message key="showroom.form.crumbAdd" var="crumbSub"/></c:otherwise>
</c:choose>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1><c:choose><c:when test="${isEdit}"><span class="mono"><c:out value="${editing.code}"/></span></c:when><c:otherwise><fmt:message key="receipt.admin.add"/></c:otherwise></c:choose></h1>
                    <p><fmt:message key="receipt.form.intro"/></p>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/stock-receipts${isEdit ? '/view?id=' += editing.id : ''}"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="showroom.form.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/stock-receipts/${isEdit ? 'update' : 'create'}" method="post" novalidate class="card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}"><input type="hidden" name="id" value="${editing.id}"></c:if>

                <section class="set">
                    <div><h3><fmt:message key="receipt.form.info"/></h3><p><fmt:message key="receipt.form.infoNote"/></p></div>
                    <div class="form">
                        <div class="fld">
                            <label for="supplierId"><fmt:message key="receipt.supplier"/> *</label>
                            <select id="supplierId" name="supplierId" class="inp ${not empty errors.supplierId ? 'is-invalid' : ''}">
                                <option value=""><fmt:message key="receipt.form.pickSupplier"/></option>
                                <c:forEach var="s" items="${suppliers}"><option value="${s.id}" ${form.supplierId == s.id ? 'selected' : ''}><c:out value="${s.name}"/></option></c:forEach>
                            </select>
                            <span class="invalid-feedback"><c:out value="${errors.supplierId}"/></span>
                            <c:if test="${empty suppliers}"><span class="hint"><a class="u" href="${ctx}/admin/suppliers/new"><fmt:message key="supplier.admin.add"/></a></span></c:if>
                        </div>
                        <div class="fld full">
                            <label for="note"><fmt:message key="receipt.note"/></label>
                            <textarea id="note" name="note" rows="2" maxlength="500" class="inp ${not empty errors.note ? 'is-invalid' : ''}"><c:out value="${form.note}"/></textarea>
                            <span class="invalid-feedback"><c:out value="${errors.note}"/></span>
                        </div>
                    </div>
                </section>

                <div class="card-h"><div><h3><fmt:message key="receipt.lines"/></h3><div class="sub"><fmt:message key="receipt.form.linesNote"/></div></div>
                    <button type="button" class="btn" id="addLine"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="receipt.form.addLine"/></button>
                </div>
                <c:if test="${not empty errors.lines}"><div class="alert alert-danger" style="margin:10px 16px 0"><span><c:out value="${errors.lines}"/></span></div></c:if>
                <div class="tbl-wrap" style="margin-top:10px">
                    <table class="tbl inv-lines" id="lines">
                        <thead><tr>
                            <th><fmt:message key="receipt.variant"/></th>
                            <th class="right"><fmt:message key="receipt.qty"/></th>
                            <th class="right"><fmt:message key="receipt.unitCost"/></th>
                            <th class="right"><fmt:message key="receipt.lineTotal"/></th>
                            <th class="act"></th>
                        </tr></thead>
                        <tbody>
                        <c:forEach var="ln" items="${form.lines}" varStatus="st">
                            <c:set var="lineErr" value="${errors['line' += st.index]}"/>
                            <tr>
                                <td>
                                    <select name="variantId" class="inp ${not empty lineErr ? 'is-invalid' : ''}" aria-label="<fmt:message key='receipt.variant'/>">
                                        <option value=""><fmt:message key="receipt.form.pickVariant"/></option>
                                        <c:forEach var="v" items="${variants}"><option value="${v.id}" ${ln.variantId == v.id ? 'selected' : ''}><c:out value="${v.sku} — ${v.product.name}${empty v.label ? '' : ' (' += v.label += ')'}"/></option></c:forEach>
                                    </select>
                                    <c:if test="${not empty lineErr}"><div class="line-err"><c:out value="${lineErr}"/></div></c:if>
                                </td>
                                <td class="right"><input type="number" name="qty" min="1" max="100000" class="inp qty right" value="<c:out value='${ln.qty}'/>" aria-label="<fmt:message key='receipt.qty'/>"></td>
                                <td class="right"><input type="text" name="unitCost" inputmode="numeric" class="inp cost right" value="<c:out value='${ln.unitCost}'/>" aria-label="<fmt:message key='receipt.unitCost'/>"></td>
                                <td class="right num line-total">0</td>
                                <td class="act"><button type="button" class="btn sm ghost" data-remove aria-label="<fmt:message key='receipt.form.removeLine'/>"><svg class="ic"><use href="#i-x"/></svg></button></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
                <div class="inv-total">
                    <span><fmt:message key="receipt.totalQty"/>: <span class="num" id="sumQty">0</span></span>
                    <span><fmt:message key="receipt.totalCost"/>: <span class="num" id="sumCost">0</span> ₫</span>
                </div>

                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/stock-receipts"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="${isEdit ? 'showroom.form.save' : 'receipt.form.saveDraft'}"/></button>
                </div>
            </form>

            <%-- Mẫu 1 dòng trống, stock-receipt.js chép ra khi bấm Thêm dòng --%>
            <template id="lineTpl">
                <tr>
                    <td>
                        <select name="variantId" class="inp" aria-label="<fmt:message key='receipt.variant'/>">
                            <option value=""><fmt:message key="receipt.form.pickVariant"/></option>
                            <c:forEach var="v" items="${variants}"><option value="${v.id}"><c:out value="${v.sku} — ${v.product.name}${empty v.label ? '' : ' (' += v.label += ')'}"/></option></c:forEach>
                        </select>
                    </td>
                    <td class="right"><input type="number" name="qty" min="1" max="100000" value="1" class="inp qty right" aria-label="<fmt:message key='receipt.qty'/>"></td>
                    <td class="right"><input type="text" name="unitCost" inputmode="numeric" class="inp cost right" aria-label="<fmt:message key='receipt.unitCost'/>"></td>
                    <td class="right num line-total">0</td>
                    <td class="act"><button type="button" class="btn sm ghost" data-remove aria-label="<fmt:message key='receipt.form.removeLine'/>"><svg class="ic"><use href="#i-x"/></svg></button></td>
                </tr>
            </template>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
<script src="${ctx}/assets/js/stock-receipt.js"></script>
</body>
</html>
