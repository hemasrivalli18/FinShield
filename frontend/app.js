const API = "http://localhost:8080/api";

let chart;

const money = n =>
    new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR",
        maximumFractionDigits: 0
    }).format(Number(n || 0));

async function loadDashboard() {
    try {
        const [dashResponse, txResponse] = await Promise.all([
            fetch(`${API}/dashboard`),
            fetch(`${API}/transactions`)
        ]);

        if (!dashResponse.ok || !txResponse.ok) {
            throw new Error("Backend request failed");
        }

        const dash = await dashResponse.json();
        const txs = await txResponse.json();

        document.getElementById("income").textContent =
            money(dash.income);

        document.getElementById("expenses").textContent =
            money(dash.expenses);

        document.getElementById("balance").textContent =
            money(dash.balance);

        document.getElementById("txCount").textContent =
            txs.length;

        document.getElementById("fraudCount").textContent =
            dash.suspicious;

        renderChart(dash.income, dash.expenses);
        renderTransactions(txs);

    } catch (error) {
        console.error(error);

        document.getElementById("formMessage").textContent =
            "Backend is not running. Start Spring Boot on port 8080.";
    }
}

function renderChart(income, expenses) {

    const ctx = document.getElementById("moneyChart");

    if (!ctx) return;

    if (chart) {
        chart.destroy();
    }

    chart = new Chart(ctx, {
        type: "doughnut",

        data: {
            labels: ["Income", "Expenses"],

            datasets: [{
                data: [income, expenses]
            }]
        },

        options: {
            responsive: true,

            plugins: {
                legend: {
                    position: "bottom"
                }
            }
        }
    });
}

function renderTransactions(txs) {

    const body = document.getElementById("transactions");

    if (!txs.length) {

        body.innerHTML = `
            <tr>
                <td colspan="5" class="empty">
                    No transactions yet. Add your first transaction above.
                </td>
            </tr>
        `;

        return;
    }

    body.innerHTML = txs.map(t => {

        const riskClass =
            t.suspicious ? "high" : "low";

        const riskText =
            t.suspicious
                ? `High · ${t.riskScore}`
                : `Safe · ${t.riskScore}`;

        const sign =
            t.type === "INCOME" ? "+" : "-";

        return `
            <tr>

                <td>
                    <strong>
                        ${escapeHtml(t.description || "Transaction")}
                    </strong>
                    <br>
                    <small>
                        ${new Date(t.createdAt).toLocaleString()}
                    </small>
                </td>

                <td>
                    ${escapeHtml(t.category)}
                </td>

                <td>
                    ${escapeHtml(t.location || "—")}
                </td>

                <td class="${
                    t.type === "INCOME"
                        ? "amount-income"
                        : "amount-expense"
                }">
                    ${sign}${money(t.amount)}
                </td>

                <td>
                    <span class="risk ${riskClass}">
                        ${riskText}
                    </span>
                </td>

            </tr>
        `;

    }).join("");
}

function escapeHtml(value) {

    return String(value).replace(/[&<>"']/g, c => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    }[c]));
}

document
    .getElementById("transactionForm")
    .addEventListener("submit", async e => {

        e.preventDefault();

        const payload = {

            type: document.getElementById("type").value,

            amount:
                Number(document.getElementById("amount").value),

            category:
                document.getElementById("category").value,

            location:
                document.getElementById("location").value,

            description:
                document.getElementById("description").value
        };

        const message =
            document.getElementById("formMessage");

        try {

            const response = await fetch(
                `${API}/transactions`,
                {
                    method: "POST",

                    headers: {
                        "Content-Type": "application/json"
                    },

                    body: JSON.stringify(payload)
                }
            );

            if (!response.ok) {
                throw new Error("Failed to save transaction");
            }

            const saved =
                await response.json();

            message.textContent =
                saved.suspicious
                    ? `⚠ Suspicious transaction detected. Risk score: ${saved.riskScore}`
                    : "Transaction added successfully.";

            e.target.reset();

            await loadDashboard();

        } catch (error) {

            console.error(error);

            message.textContent =
                "Could not save transaction. Check the backend and database.";
        }
    });

loadDashboard();