<%-- Mảnh HTML trả cho fetch: 2 tin vừa lưu (câu hỏi + câu trả lời) (F8 – Phạm Nhựt Gia Huy). --%>
<c:set var="showCart" value="true"/>
<c:forEach var="m" items="${turn}"><%@ include file="/WEB-INF/views/advisor/_message.jspf" %></c:forEach>
