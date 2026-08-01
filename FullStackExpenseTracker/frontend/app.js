const API = "http://localhost:8080/api";
let token = localStorage.getItem("expense_token");

function showMessage(text, error=false) {
    const el = document.getElementById("message");
    el.textContent = text;
    el.style.color = error ? "#dc2626" : "#16a34a";
}

function setLoggedIn(value) {
    document.getElementById("auth").classList.toggle("hidden", value);
    document.getElementById("app").classList.toggle("hidden", !value);
    document.getElementById("logoutBtn").classList.toggle("hidden", !value);
}

async function request(url, options={}) {
    options.headers = {...options.headers, "Content-Type":"application/json"};
    if (token) options.headers.Authorization = "Bearer " + token;
    const response = await fetch(API + url, options);
    const data = await response.json().catch(() => ({}));
    if (!response.ok) throw new Error(data.error || "Request failed");
    return data;
}

async function signup() {
    try {
        await request("/auth/signup", {
            method:"POST",
            body:JSON.stringify({
                username: document.getElementById("signupUsername").value,
                password: document.getElementById("signupPassword").value
            })
        });
        showMessage("Account created. Please login.");
    } catch(e) { showMessage(e.message, true); }
}

async function login() {
    try {
        const data = await request("/auth/login", {
            method:"POST",
            body:JSON.stringify({
                username: document.getElementById("loginUsername").value,
                password: document.getElementById("loginPassword").value
            })
        });
        token = data.token;
        localStorage.setItem("expense_token", token);
        setLoggedIn(true);
        loadExpenses();
        showMessage("Login successful");
    } catch(e) { showMessage(e.message, true); }
}

document.getElementById("logoutBtn").onclick = () => {
    token = null;
    localStorage.removeItem("expense_token");
    setLoggedIn(false);
};

async function loadExpenses() {
    try {
        const expenses = await request("/expenses");
        const rows = document.getElementById("expenseRows");
        rows.innerHTML = "";
        expenses.forEach(e => {
            const tr = document.createElement("tr");
            tr.innerHTML = `
                <td>${escapeHtml(e.category)}</td>
                <td>${Number(e.amount).toFixed(2)}</td>
                <td>${formatDate(e.createdAt)}</td>
                <td>${formatDate(e.updatedAt)}</td>
                <td>${escapeHtml(e.comments || "")}</td>
                <td>
                    <button onclick='editExpense(${JSON.stringify(e)})'>Edit</button>
                    <button class="secondary" onclick="deleteExpense(${e.id})">Delete</button>
                </td>`;
            rows.appendChild(tr);
        });
        drawChart(await request("/expenses/distribution"));
    } catch(e) {
        showMessage(e.message, true);
        if (e.message.includes("401")) {
            token = null;
            localStorage.removeItem("expense_token");
            setLoggedIn(false);
        }
    }
}

async function saveExpense() {
    const id = document.getElementById("expenseId").value;
    const payload = {
        category: document.getElementById("category").value,
        amount: Number(document.getElementById("amount").value),
        comments: document.getElementById("comments").value
    };
    try {
        await request(id ? `/expenses/${id}` : "/expenses", {
            method: id ? "PUT" : "POST",
            body: JSON.stringify(payload)
        });
        clearForm();
        loadExpenses();
        showMessage(id ? "Expense updated" : "Expense added");
    } catch(e) { showMessage(e.message, true); }
}

function editExpense(e) {
    document.getElementById("expenseId").value = e.id;
    document.getElementById("category").value = e.category;
    document.getElementById("amount").value = e.amount;
    document.getElementById("comments").value = e.comments || "";
    window.scrollTo({top:0, behavior:"smooth"});
}

async function deleteExpense(id) {
    if (!confirm("Delete this expense?")) return;
    try {
        await request(`/expenses/${id}`, {method:"DELETE"});
        loadExpenses();
        showMessage("Expense deleted");
    } catch(e) { showMessage(e.message, true); }
}

function clearForm() {
    document.getElementById("expenseId").value = "";
    document.getElementById("category").value = "";
    document.getElementById("amount").value = "";
    document.getElementById("comments").value = "";
}

function formatDate(v) {
    return v ? new Date(v).toLocaleString() : "";
}

function escapeHtml(v) {
    return String(v).replace(/[&<>"']/g, c => ({
        "&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#039;"
    }[c]));
}

function drawChart(data) {
    const canvas = document.getElementById("chart");
    const ctx = canvas.getContext("2d");
    ctx.clearRect(0,0,canvas.width,canvas.height);

    const entries = Object.entries(data);
    const total = entries.reduce((s, [,v]) => s + Number(v), 0);
    const cx=250, cy=150, r=100;
    let start = -Math.PI/2;
    const legend = document.getElementById("legend");
    legend.innerHTML = "";

    entries.forEach(([category,value], i) => {
        const angle = total ? Number(value)/total*Math.PI*2 : 0;
        ctx.beginPath();
        ctx.moveTo(cx,cy);
        ctx.arc(cx,cy,r,start,start+angle);
        ctx.closePath();
        ctx.fillStyle = `hsl(${(i*67)%360},70%,55%)`;
        ctx.fill();

        const item = document.createElement("span");
        item.style.marginRight = "15px";
        item.textContent = `${category}: ${Number(value).toFixed(2)}`;
        legend.appendChild(item);
        start += angle;
    });
}

setLoggedIn(!!token);
if (token) loadExpenses();
