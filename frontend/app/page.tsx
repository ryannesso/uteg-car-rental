'use client';

import { useState } from 'react';
import { AvailabilityResponse, ApiError } from '@/types/availability';

export default function AvailabilityPage() {
  const [from, setFrom] = useState('');
  const [to, setTo] = useState('');
  const [results, setResults] = useState<AvailabilityResponse[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const checkAvailability = async () => {
    if (!from || !to) {
      setError("Please select both dates");
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const apiUrl = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api/v1';
      const response = await fetch(`${apiUrl}/availability?from=${from}&to=${to}`);

      if (!response.ok) {
        const errorData: ApiError = await response.json();
        throw new Error(errorData.message || "Failed to fetch data");
      }

      const data: AvailabilityResponse[] = await response.json();
      setResults(data);
    } catch (err: any) {
      setError(err.message);
      setResults([]);
    } finally {
      setLoading(false);
    }
  };

  return (
      <div className="p-8 max-w-5xl mx-auto">
        <h1 className="text-2xl font-bold mb-6">Car Rental Availability</h1>

        {/* Filters */}
        <div className="flex gap-4 mb-8 items-end bg-gray-50 p-4 rounded-lg">
          <div>
            <label className="block text-sm font-medium mb-1">From</label>
            <input
                type="date"
                className="border p-2 rounded"
                value={from}
                onChange={(e) => setFrom(e.target.value)}
            />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">To (Exclusive)</label>
            <input
                type="date"
                className="border p-2 rounded"
                value={to}
                onChange={(e) => setTo(e.target.value)}
            />
          </div>
          <button
              onClick={checkAvailability}
              disabled={loading}
              className="bg-blue-600 text-white px-6 py-2 rounded hover:bg-blue-700 disabled:bg-gray-400"
          >
            {loading ? 'Checking...' : 'Check Availability'}
          </button>
        </div>

        {/* Error Message */}
        {error && (
            <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-6">
              {error}
            </div>
        )}

        {/* Results Table */}
        <div className="overflow-x-auto border rounded-lg">
          <table className="w-full text-left">
            <thead className="bg-gray-100">
            <tr>
              <th className="p-3 border-b">Model</th>
              <th className="p-3 border-b">Status</th>
              <th className="p-3 border-b">Estimated Price</th>
              <th className="p-3 border-b">Conflicts</th>
            </tr>
            </thead>
            <tbody>
            {results.map((car) => (
                <tr key={car.carId} className="hover:bg-gray-50">
                  <td className="p-3 border-b font-medium">{car.model}</td>
                  <td className="p-3 border-b">
                    {car.isAvailable ? (
                        <span className="text-green-600 font-semibold">Available</span>
                    ) : (
                        <span className="text-red-600 font-semibold">Not available</span>
                    )}
                  </td>
                  <td className="p-3 border-b">
                    {car.estimatedPrice ? `${car.estimatedPrice.toFixed(2)} €` : 'N/A'}
                  </td>
                  <td className="p-3 border-b">
                    {car.conflicts > 0 && (
                        <span className="bg-orange-100 text-orange-800 text-xs font-bold px-2.5 py-0.5 rounded-full border border-orange-200">
                      {car.conflicts} Conflict(s)
                    </span>
                    )}
                  </td>
                </tr>
            ))}
            {results.length === 0 && !loading && !error && (
                <tr>
                  <td colSpan={4} className="p-8 text-center text-gray-500">
                    Select dates and click check to see availability
                  </td>
                </tr>
            )}
            </tbody>
          </table>
        </div>
      </div>
  );
}