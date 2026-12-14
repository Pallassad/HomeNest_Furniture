<%-- Mảnh HTML trả cho fetch khi AI lỗi giữa chừng (F8 – Phạm Nhựt Gia Huy): bong bóng câu vừa gửi (không lưu CSDL) + khối dự phòng. --%>
<article class="ai-msg ai-me">
    <div class="ai-who"><b><fmt:message key="ai.you"/></b></div>
    <div class="ai-txt"><c:out value="${question}"/></div>
</article>
<article class="ai-msg ai-bot ai-fallback" data-fallback="1">
    <div class="ai-who"><b><fmt:message key="ai.bot"/></b></div>
    <%@ include file="/WEB-INF/views/advisor/_fallback.jspf" %>
</article>
