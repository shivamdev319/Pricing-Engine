import { useEffect, useState } from "react";
import {
  getConfigurations,
  getCyclePrice,
  getParts,
  getPartPriceHistory,
  addPartPrice,
} from "./api";

export default function App() {
  const [tab, setTab] = useState("calculator");
  const [configs, setConfigs] = useState([]);
  const [parts, setParts] = useState([]);
  const [loadError, setLoadError] = useState("");

  // Price calculator state
  const [selectedConfigId, setSelectedConfigId] = useState("");
  const [pricingDate, setPricingDate] = useState("2026-12-01");
  const [quote, setQuote] = useState(null);
  const [calcError, setCalcError] = useState("");

  // Price management state
  const [selectedPartId, setSelectedPartId] = useState("");
  const [newPrice, setNewPrice] = useState("");
  const [effectiveFrom, setEffectiveFrom] = useState("2027-01-01");
  const [history, setHistory] = useState([]);
  const [statusMsg, setStatusMsg] = useState("");

  // 1. Load cycle configurations and parts on startup
  useEffect(() => {
    async function loadInitialData() {
      try {
        const [configData, partData] = await Promise.all([
          getConfigurations(),
          getParts(),
        ]);

        setConfigs(configData);
        if (configData.length > 0) {
          setSelectedConfigId(String(configData[0].id));
        }

        setParts(partData);
        if (partData.length > 0) {
          setSelectedPartId(String(partData[0].id));
        }
        setLoadError("");
      } catch (err) {
        setLoadError(err.message);
      }
    }

    loadInitialData();
  }, []);

  // 2. Fetch cycle price breakdown whenever model or date changes
  useEffect(() => {
    if (!selectedConfigId || !pricingDate) return;

    async function fetchQuote() {
      try {
        const data = await getCyclePrice(selectedConfigId, pricingDate);
        setQuote(data);
        setCalcError("");
      } catch (err) {
        setQuote(null);
        setCalcError(err.message);
      }
    }

    fetchQuote();
  }, [selectedConfigId, pricingDate]);

  // 3. Fetch price history whenever selected part changes
  useEffect(() => {
    if (!selectedPartId) return;

    async function fetchHistory() {
      try {
        const data = await getPartPriceHistory(selectedPartId);
        setHistory(data);
      } catch (err) {
        setHistory([]);
        setStatusMsg(err.message);
      }
    }

    fetchHistory();
  }, [selectedPartId]);

  // 4. Submit a new effective-dated price for a part
  const handlePriceUpdate = async (e) => {
    e.preventDefault();
    setStatusMsg("");

    try {
      await addPartPrice(selectedPartId, parseFloat(newPrice), effectiveFrom);
      setStatusMsg("Price updated successfully.");
      setNewPrice("");

      // Refresh price history and current quote
      const updatedHistory = await getPartPriceHistory(selectedPartId);
      setHistory(updatedHistory);

      if (selectedConfigId && pricingDate) {
        const updatedQuote = await getCyclePrice(selectedConfigId, pricingDate);
        setQuote(updatedQuote);
      }
    } catch (err) {
      setStatusMsg(err.message);
    }
  };

  return (
    <div style={{ maxWidth: 900, margin: "32px auto", fontFamily: "system-ui, sans-serif", padding: "0 16px" }}>
      <h1>Hero Cycles Pricing Engine</h1>

      {loadError && (
        <p style={{ color: "crimson", fontWeight: "bold" }}>
          Backend connection error: {loadError}
        </p>
      )}

      <div style={{ display: "flex", gap: 12, marginBottom: 24 }}>
        <button
          onClick={() => setTab("calculator")}
          style={{ padding: "8px 16px", fontWeight: tab === "calculator" ? "bold" : "normal" }}
        >
          Price Calculator
        </button>
        <button
          onClick={() => setTab("parts")}
          style={{ padding: "8px 16px", fontWeight: tab === "parts" ? "bold" : "normal" }}
        >
          Manage Part Prices
        </button>
      </div>

      {tab === "calculator" && (
        <div style={{ display: "grid", gridTemplateColumns: "1fr 1.5fr", gap: 24 }}>
          <div style={{ border: "1px solid #ddd", borderRadius: 8, padding: 16 }}>
            <h3>Configuration &amp; Date</h3>

            <label style={{ display: "block", marginBottom: 12 }}>
              Cycle Model:
              <select
                value={selectedConfigId}
                onChange={(e) => setSelectedConfigId(e.target.value)}
                style={{ display: "block", width: "100%", padding: 8, marginTop: 4 }}
              >
                {configs.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.modelName}
                  </option>
                ))}
              </select>
            </label>

            <label style={{ display: "block" }}>
              Pricing As Of Date:
              <input
                type="date"
                value={pricingDate}
                onChange={(e) => setPricingDate(e.target.value)}
                style={{ display: "block", width: "100%", padding: 8, marginTop: 4 }}
              />
            </label>
          </div>

          <div style={{ border: "1px solid #ddd", borderRadius: 8, padding: 16 }}>
            <h3>Component Price Breakdown</h3>
            {calcError && <p style={{ color: "crimson" }}>{calcError}</p>}

            {quote && (
              <>
                <p style={{ color: "#555" }}>
                  <strong>{quote.modelName}</strong> — Quote for <strong>{quote.pricingDate}</strong>
                </p>
                <table width="100%" cellPadding="6" style={{ borderCollapse: "collapse" }}>
                  <thead>
                    <tr style={{ borderBottom: "1px solid #ccc" }}>
                      <th align="left">Component</th>
                      <th>Qty</th>
                      <th align="right">Unit (Rs.)</th>
                      <th align="right">Subtotal (Rs.)</th>
                    </tr>
                  </thead>
                  <tbody>
                    {quote.breakdown.map((item, i) => (
                      <tr key={i} style={{ borderBottom: "1px solid #eee" }}>
                        <td>
                          {item.partName} <small style={{ color: "#666" }}>({item.category})</small>
                        </td>
                        <td align="center">{item.quantity}</td>
                        <td align="right">{Number(item.unitPrice).toFixed(2)}</td>
                        <td align="right">{Number(item.lineTotal).toFixed(2)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
                <h2 style={{ textAlign: "right", marginTop: 16 }}>
                  Total: Rs. {Number(quote.totalPrice).toFixed(2)}
                </h2>
              </>
            )}
          </div>
        </div>
      )}

      {tab === "parts" && (
        <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 24 }}>
          <form onSubmit={handlePriceUpdate} style={{ border: "1px solid #ddd", borderRadius: 8, padding: 16 }}>
            <h3>Schedule New Part Price</h3>

            <label style={{ display: "block", marginBottom: 12 }}>
              Select Part:
              <select
                value={selectedPartId}
                onChange={(e) => setSelectedPartId(e.target.value)}
                style={{ display: "block", width: "100%", padding: 8, marginTop: 4 }}
              >
                {parts.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.name} ({p.category})
                  </option>
                ))}
              </select>
            </label>

            <label style={{ display: "block", marginBottom: 12 }}>
              New Price (Rs.):
              <input
                type="number"
                step="0.01"
                required
                value={newPrice}
                onChange={(e) => setNewPrice(e.target.value)}
                style={{ display: "block", width: "100%", padding: 8, marginTop: 4 }}
              />
            </label>

            <label style={{ display: "block", marginBottom: 12 }}>
              Effective From:
              <input
                type="date"
                required
                value={effectiveFrom}
                onChange={(e) => setEffectiveFrom(e.target.value)}
                style={{ display: "block", width: "100%", padding: 8, marginTop: 4 }}
              />
            </label>

            <button type="submit" style={{ padding: "8px 16px" }}>
              Save New Price
            </button>
            {statusMsg && <p style={{ marginTop: 12 }}>{statusMsg}</p>}
          </form>

          <div style={{ border: "1px solid #ddd", borderRadius: 8, padding: 16 }}>
            <h3>Price History</h3>
            <table width="100%" cellPadding="6">
              <thead>
                <tr style={{ borderBottom: "1px solid #ccc" }}>
                  <th align="left">Effective From</th>
                  <th align="left">Effective To</th>
                  <th align="right">Price (Rs.)</th>
                </tr>
              </thead>
              <tbody>
                {history.map((h) => (
                  <tr key={h.id}>
                    <td>{h.effectiveFrom}</td>
                    <td>{h.effectiveTo || "Active"}</td>
                    <td align="right">{Number(h.price).toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}