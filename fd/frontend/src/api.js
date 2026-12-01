const BASE_URL = import.meta.env.VITE_API_URL || "http://localhost:8081/api";

export async function getConfigurations() {
  const res = await fetch(`${BASE_URL}/configurations`);
  if (!res.ok) throw new Error("Failed to load cycle configurations");
  return res.json();
}

export async function getCyclePrice(configId, date) {
  const res = await fetch(`${BASE_URL}/configurations/${configId}/price?date=${date}`);
  if (!res.ok) throw new Error("No price found for the selected date");
  return res.json();
}

export async function getParts() {
  const res = await fetch(`${BASE_URL}/parts`);
  if (!res.ok) throw new Error("Failed to load parts");
  return res.json();
}

export async function getPartPriceHistory(partId) {
  const res = await fetch(`${BASE_URL}/parts/${partId}/prices`);
  if (!res.ok) throw new Error("Failed to load price history");
  return res.json();
}

export async function addPartPrice(partId, price, effectiveFrom) {
  const res = await fetch(`${BASE_URL}/parts/${partId}/prices`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ price, effectiveFrom }),
  });
  if (!res.ok) throw new Error("Failed to save new price");
  return res.json();
}