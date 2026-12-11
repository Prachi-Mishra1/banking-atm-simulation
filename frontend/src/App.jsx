import { useCallback, useEffect, useState } from "react";
import api from "./services/api";
import "./App.css";

const ACCOUNT_NUMBER = "1000000001";

function App() {
  const [activeTab, setActiveTab] = useState("Dashboard");
  const [authMode, setAuthMode] = useState("login");
  const [authName, setAuthName] = useState("");
  const [authEmail, setAuthEmail] = useState("");
  const [authPassword, setAuthPassword] = useState("");
  const [authError, setAuthError] = useState("");
  const [authLoading, setAuthLoading] = useState(false);
  const [account, setAccount] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [amount, setAmount] = useState("");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
const [newAccountHolderName, setNewAccountHolderName] = useState("");
const [newAccountType, setNewAccountType] = useState("SAVINGS");
const [creatingAccount, setCreatingAccount] = useState(false);

  const menuItems = [
    "Dashboard",
    "My Account",
    "Deposit",
    "Withdraw",
    "Transactions"
  ];

  const fetchBankingData = useCallback(async () => {
    try {
      setError("");

      const accountsResponse = await api.get("/accounts");
      const accounts = accountsResponse.data;

      if (!accounts || accounts.length === 0) {
        setAccount(null);
        setTransactions([]);
        setError("No account is linked to this user yet.");
        return;
      }

      const accountNumber = accounts[0].accountNumber;

      const [accountResponse, transactionResponse] = await Promise.all([
        api.get(`/accounts/${accountNumber}`),
        api.get(`/accounts/${accountNumber}/transactions`)
      ]);

      setAccount(accountResponse.data);
      setTransactions(transactionResponse.data);
    } catch (err) {
      console.error("API Error:", err);
      setError("Unable to load account data. Please check your login and backend.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (sessionStorage.getItem("token")) {
      fetchBankingData();
    } else {
      setLoading(false);
    }
  }, [fetchBankingData]);

  const handleAuth = async (event) => {
    event.preventDefault();
    setAuthError("");
    setAuthLoading(true);

    try {
      const endpoint = authMode === "login"
        ? "/auth/login"
        : "/auth/register";

      const payload = authMode === "login"
        ? { email: authEmail, password: authPassword }
        : { fullName: authName, email: authEmail, password: authPassword };

      const response = await api.post(endpoint, payload);

      sessionStorage.setItem("token", response.data.token);
      setAuthPassword("");
      setLoading(true);

      await fetchBankingData();
    } catch (err) {
      setAuthError(
        err.response?.data?.message ||
        err.response?.data?.error ||
        "Authentication failed. Check your details."
      );
    } finally {
      setAuthLoading(false);
    }
  };

  const handleLogout = () => {
    sessionStorage.removeItem("token");
    setAccount(null);
    setTransactions([]);
    setAuthPassword("");
    setLoading(false);
    setAuthMode("login");
  };
  const handleCreateAccount = async (event) => {
    event.preventDefault();
    setCreatingAccount(true);
    setError("");

    try {
      const accountNumber = String(
        Math.floor(1000000000 + Math.random() * 9000000000)
      );

      await api.post("/accounts", {
        accountHolderName: newAccountHolderName.trim(),
        accountNumber,
        accountType: newAccountType,
      });

      setMessage("Account created successfully!");
      setLoading(true);
      await fetchBankingData();
    } catch (err) {
      setError(err.response?.data?.message || "Unable to create account. Please try again.");
    } finally {
      setCreatingAccount(false);
    }
  };
  const formatCurrency = (value) =>
    new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      minimumFractionDigits: 2
    }).format(Number(value) || 0);

  const formatDate = (date) =>
    new Date(date).toLocaleString("en-IN", {
      day: "2-digit",
      month: "short",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit"
    });

  const handleTransaction = async (event) => {
    event.preventDefault();

    const numericAmount = Number(amount);

    if (!Number.isFinite(numericAmount) || numericAmount <= 0) {
      setError("Please enter an amount greater than zero.");
      return;
    }

    setSubmitting(true);
    setError("");
    setMessage("");

    try {
      const operation = activeTab.toLowerCase();

      await api.post(
        `/accounts/${account.accountNumber}/${operation}`,
        { amount: numericAmount }
      );

      setMessage(
        `${operation === "deposit" ? "Deposit" : "Withdrawal"} successful!`
      );

      setAmount("");
      await fetchBankingData();
    } catch (err) {
      console.error("Transaction Error:", err);

      const serverMessage =
        err.response?.data?.message ||
        err.response?.data?.error ||
        "Transaction failed. Please check the amount and try again.";

      setError(serverMessage);
    } finally {
      setSubmitting(false);
    }
  };

  const renderTransactions = (items) => {
    if (items.length === 0) {
      return <p>No transactions found.</p>;
    }

    return items.map((transaction) => {
      const isDeposit = transaction.type === "DEPOSIT";

      return (
        <div className="transaction-row" key={transaction.id}>
          <div className={`transaction-icon ${isDeposit ? "deposit" : "withdrawal"}`}>
            {isDeposit ? "+" : "-"}
          </div>

          <div className="transaction-info">
            <strong>{transaction.type}</strong>
            <small>{formatDate(transaction.timestamp)}</small>
          </div>

          <strong className={isDeposit ? "credit" : "debit"}>
            {isDeposit ? "+" : "-"} {formatCurrency(transaction.amount)}
          </strong>
        </div>
      );
    });
  };

  if (!sessionStorage.getItem("token")) {
    return (
      <div style={{ minHeight: "100vh", display: "flex", alignItems: "center", justifyContent: "center", background: "linear-gradient(135deg, #172554, #264caa, #477bf0)", padding: "24px" }}>
        <div style={{ width: "100%", maxWidth: "420px", background: "#ffffff", borderRadius: "18px", padding: "36px", boxShadow: "0 20px 60px rgba(0,0,0,0.2)" }}>
          <h1 style={{ margin: "0 0 6px", color: "#264caa" }}>Swift Bank</h1>
          <p style={{ color: "#64748b", marginBottom: "28px" }}>Your banking, made simple and secure.</p>

          <h2 style={{ marginBottom: "8px", color: "#172554" }}>
            {authMode === "login" ? "Welcome back" : "Create your account"}
          </h2>
          <p style={{ color: "#64748b", marginBottom: "22px" }}>
            {authMode === "login" ? "Sign in to continue to your dashboard." : "Register to get started with Swift Bank."}
          </p>

          <form onSubmit={handleAuth}>
            {authMode === "register" && (
              <input
                type="text"
                placeholder="Full name"
                value={authName}
                onChange={(e) => setAuthName(e.target.value)}
                required
                style={{ width: "100%", boxSizing: "border-box", padding: "13px", marginBottom: "14px", border: "1px solid #cbd5e1", borderRadius: "8px" }}
              />
            )}

            <input
              type="email"
              placeholder="Email address"
              value={authEmail}
              onChange={(e) => setAuthEmail(e.target.value)}
              required
              style={{ width: "100%", boxSizing: "border-box", padding: "13px", marginBottom: "14px", border: "1px solid #cbd5e1", borderRadius: "8px" }}
            />

            <input
              type="password"
              placeholder="Password"
              value={authPassword}
              onChange={(e) => setAuthPassword(e.target.value)}
              minLength={8}
              required
              style={{ width: "100%", boxSizing: "border-box", padding: "13px", marginBottom: "16px", border: "1px solid #cbd5e1", borderRadius: "8px" }}
            />

            {authError && (
              <p style={{ color: "#dc2626", fontSize: "14px", marginBottom: "14px" }}>{authError}</p>
            )}

            <button
              type="submit"
              disabled={authLoading}
              style={{ width: "100%", padding: "14px", background: "#264caa", color: "#fff", border: "none", borderRadius: "8px", fontWeight: "600", cursor: "pointer" }}
            >
              {authLoading ? "Please wait..." : authMode === "login" ? "Login" : "Create account"}
            </button>
          </form>

          <p style={{ textAlign: "center", marginTop: "22px", color: "#64748b" }}>
            {authMode === "login" ? "New to Swift Bank?" : "Already have an account?"}
            <button
              type="button"
              onClick={() => {
                setAuthMode(authMode === "login" ? "register" : "login");
                setAuthError("");
              }}
              style={{ marginLeft: "6px", color: "#264caa", background: "none", border: "none", fontWeight: "600", cursor: "pointer" }}
            >
              {authMode === "login" ? "Register" : "Login"}
            </button>
          </p>
        </div>
      </div>
    );
  }

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-icon">S</div>
          <span>Swift<span className="brand-light"> Bank</span></span>
        </div>

        <p className="menu-label">MAIN MENU</p>

        <nav>
          {menuItems.map((item) => (
            <button
              key={item}
              className={`nav-item ${activeTab === item ? "active" : ""}`}
              onClick={() => {
                setActiveTab(item);
                setError("");
                setMessage("");
              }}
            >
              {item}
            </button>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <div className="profile-avatar">
            {account?.accountHolderName?.charAt(0) || "P"}
          </div>
          <div>
            <strong>{account?.accountHolderName || "Account Holder"}</strong>
            <small>Account Holder</small>
          </div>
        </div>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <div>
            <p className="eyebrow">YOUR FINANCIAL OVERVIEW</p>
            <h1>{activeTab}</h1>
          </div>

          <div className="topbar-right">
            <span className="status-dot"></span>
            <span>{loading ? "Loading..." : "Account Active"}</span>
            <button onClick={handleLogout} style={{ marginLeft: "16px", padding: "9px 16px", border: "1px solid #cbd5e1", borderRadius: "8px", background: "#fff", color: "#264caa", cursor: "pointer", fontWeight: "600" }}>
              Logout
            </button>
          </div>
        </header>

        {loading ? (
          <section className="panel">
            <h3>Loading your banking information...</h3>
          </section>
        ) : error && !account ? (
          <section className="panel">
            {error === "No account is linked to this user yet." ? (
              <>
                <h2>Create your Swift Bank account</h2>
                <p>Your login is ready. Create a bank account to access your dashboard.</p>

                <form className="create-account-form" onSubmit={handleCreateAccount}>
                  <label>Account holder name</label>
                  <input
                    type="text"
                    value={newAccountHolderName}
                    onChange={(event) => setNewAccountHolderName(event.target.value)}
                    placeholder="Enter your full name"
                    maxLength={100}
                    required
                  />

                  <label>Account type</label>
                  <select
                    value={newAccountType}
                    onChange={(event) => setNewAccountType(event.target.value)}
                  >
                    <option value="SAVINGS">Savings Account</option>
                    <option value="CURRENT">Current Account</option>
                  </select>

                  <button type="submit" disabled={creatingAccount}>
                    {creatingAccount ? "Creating account..." : "Create Account"}
                  </button>
                </form>
              </>
            ) : (
              <>
                <h3>Something went wrong</h3>
                <p>{error}</p>
                <button onClick={fetchBankingData}>Retry</button>
              </>
            )}
          </section>) : account ? (
          <>
            {activeTab === "Dashboard" && (
              <>
                <section className="welcome">
                  <div>
                    <p>WELCOME BACK, {account.accountHolderName?.toUpperCase()}</p>
                    <h2>Manage your money with confidence.</h2>
                    <span>Your banking overview at a glance.</span>
                  </div>
                  <div className="welcome-symbol">S</div>
                </section>

                <section className="stats-grid">
                  <div className="stat-card balance-card">
                    <p>AVAILABLE BALANCE</p>
                    <h2>{formatCurrency(account.balance)}</h2>
                    <span>Current account balance</span>
                  </div>

                  <div className="stat-card">
                    <p>ACCOUNT NUMBER</p>
                    <h2>•••• {account.accountNumber?.slice(-4)}</h2>
                    <span>{account.accountType} ACCOUNT</span>
                  </div>

                  <div className="stat-card">
                    <p>TOTAL TRANSACTIONS</p>
                    <h2>{transactions.length}</h2>
                    <span>Recorded transactions</span>
                  </div>
                </section>

                <section className="content-grid">
                  <div className="panel">
                    <div className="panel-heading">
                      <div>
                        <h3>Quick Actions</h3>
                        <p>Manage your everyday banking</p>
                      </div>
                    </div>

                    <div className="actions">
                      <button onClick={() => setActiveTab("Deposit")}>
                        <span className="action-icon">+</span>
                        <strong>Deposit</strong>
                        <small>Add money</small>
                      </button>

                      <button onClick={() => setActiveTab("Withdraw")}>
                        <span className="action-icon">-</span>
                        <strong>Withdraw</strong>
                        <small>Take out money</small>
                      </button>

                      <button onClick={() => setActiveTab("Transactions")}>
                        <span className="action-icon">?</span>
                        <strong>History</strong>
                        <small>View activity</small>
                      </button>
                    </div>
                  </div>

                  <div className="panel account-panel">
                    <div className="panel-heading">
                      <div>
                        <h3>Account Details</h3>
                        <p>Your account information</p>
                      </div>
                    </div>

                    <div className="detail-row">
                      <span>Account holder</span>
                      <strong>{account.accountHolderName}</strong>
                    </div>

                    <div className="detail-row">
                      <span>Account number</span>
                      <strong>{account.accountNumber}</strong>
                    </div>

                    <div className="detail-row">
                      <span>Account type</span>
                      <strong>{account.accountType}</strong>
                    </div>
                  </div>
                </section>

                <section className="panel transactions-panel">
                  <div className="panel-heading">
                    <div>
                      <h3>Recent Transactions</h3>
                      <p>Your latest account activity</p>
                    </div>
                    <button
                      className="view-all"
                      onClick={() => setActiveTab("Transactions")}
                    >
                      View all ?
                    </button>
                  </div>

                  {renderTransactions(transactions.slice(0, 5))}
                </section>
              </>
            )}

            {(activeTab === "Deposit" || activeTab === "Withdraw") && (
              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <h3>{activeTab} Money</h3>
                    <p>
                      {activeTab === "Deposit"
                        ? "Add money to your account."
                        : "Withdraw money from your account."}
                    </p>
                  </div>
                </div>

                <div className="detail-row">
                  <span>Current available balance</span>
                  <strong>{formatCurrency(account.balance)}</strong>
                </div>

                <form onSubmit={handleTransaction}>
                  <label
                    htmlFor="transaction-amount"
                    style={{ display: "block", margin: "20px 0 8px", fontWeight: 700 }}
                  >
                    Enter amount (INR)
                  </label>

                  <input
                    id="transaction-amount"
                    type="number"
                    min="0.01"
                    step="0.01"
                    placeholder="Enter amount"
                    value={amount}
                    onChange={(event) => setAmount(event.target.value)}
                    required
                    style={{
                      width: "100%",
                      padding: "14px",
                      border: "1px solid #dce2ee",
                      borderRadius: "10px",
                      fontSize: "15px",
                      boxSizing: "border-box"
                    }}
                  />

                  <button
                    type="submit"
                    disabled={submitting}
                    style={{
                      marginTop: "18px",
                      padding: "13px 24px",
                      background: "#315fc1",
                      color: "white",
                      border: "none",
                      borderRadius: "9px",
                      cursor: submitting ? "not-allowed" : "pointer",
                      opacity: submitting ? 0.6 : 1
                    }}
                  >
                    {submitting ? "Processing..." : `Confirm ${activeTab}`}
                  </button>
                </form>

                {message && (
                  <p style={{ color: "#16865b", marginTop: "18px" }}>
                    {message}
                  </p>
                )}

                {error && (
                  <p style={{ color: "#d34c4c", marginTop: "18px" }}>
                    {error}
                  </p>
                )}
              </section>
            )}

            {activeTab === "Transactions" && (
              <section className="panel transactions-panel">
                <div className="panel-heading">
                  <div>
                    <h3>Transaction History</h3>
                    <p>{transactions.length} recorded transactions</p>
                  </div>
                  <button className="view-all" onClick={fetchBankingData}>
                    Refresh
                  </button>
                </div>

                {renderTransactions(transactions)}
              </section>
            )}

            {activeTab === "My Account" && (
              <section className="panel account-panel">
                <div className="panel-heading">
                  <div>
                    <h3>My Account Details</h3>
                    <p>Your saved account information</p>
                  </div>
                </div>

                <div className="detail-row">
                  <span>Account holder</span>
                  <strong>{account.accountHolderName}</strong>
                </div>
                <div className="detail-row">
                  <span>Account number</span>
                  <strong>{account.accountNumber}</strong>
                </div>
                <div className="detail-row">
                  <span>Account type</span>
                  <strong>{account.accountType}</strong>
                </div>
                <div className="detail-row">
                  <span>Available balance</span>
                  <strong>{formatCurrency(account.balance)}</strong>
                </div>
              </section>
            )}

            <footer>
              © 2026 Swift Bank. Built with Java, Spring Boot and React.
              Educational demo only.
            </footer>
          </>
        ) : null}
      </main>
    </div>
  );
}

export default App;
