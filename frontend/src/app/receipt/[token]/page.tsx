"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import {
  ApiClientError,
  fetchReceiptStatus,
  ReceiptStatusResponse,
} from "@/lib/api";
import { SnowfallBackground } from "@/components/SnowfallBackground";

export default function ReceiptPage() {
  const params = useParams<{ token: string }>();
  const token = params?.token ?? "";

  const [status, setStatus] = useState<ReceiptStatusResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!token) return;
    let active = true;
    fetchReceiptStatus(token)
      .then((data) => {
        if (active) setStatus(data);
      })
      .catch((err) => {
        if (!active) return;
        setError(
          err instanceof ApiClientError
            ? err.message
            : "Could not check your letter status right now."
        );
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [token]);

  return (
    <main className="relative min-h-screen">
      <SnowfallBackground />
      <div className="relative z-10 mx-auto max-w-lg px-5 py-12 sm:py-20">
        <header className="mb-8 flex items-center justify-between">
          <Link
            href="/"
            className="text-lg font-bold tracking-tight text-[#F7F3EA]"
          >
            dear stranger.
          </Link>
          <span className="text-[11px] uppercase tracking-[0.16em] text-[#C7D8CD]">
            ANONYMOUS KEEPSAKE ✳
          </span>
        </header>

        <div className="rounded-[24px] bg-[#F5ECE0] p-7 sm:p-9 text-[#193B2C] shadow-[0_24px_60px_rgba(0,0,0,0.3)]">
          {loading ? (
            <p className="text-center text-sm text-[#4D5E54]">
              Checking the mailbox...
            </p>
          ) : error || !status ? (
            <div className="text-center">
              <h1 className="text-xl font-bold">Receipt not found</h1>
              <p className="mt-2 text-sm text-[#4D5E54]">
                {error ||
                  "This receipt may have expired after our seasonal data deletion."}
              </p>
            </div>
          ) : (
            <div className="text-center">
              <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-full bg-[#193B2C]/10 text-xl">
                {status.hasReaction ? "🎄" : status.delivered ? "✉️" : "🕯️"}
              </div>
              <p className="mt-4 text-xs font-semibold uppercase tracking-[0.15em] text-[#5B6E63]">
                Your letter&apos;s journey
              </p>
              <h1 className="mt-2 text-2xl font-bold tracking-tight text-[#193B2C]">
                {status.hasReaction
                  ? "Your words reached someone's heart."
                  : status.delivered
                    ? "Delivered on Christmas."
                    : "Safely tucked away."}
              </h1>
              <p className="mt-3 text-[15.5px] leading-relaxed text-[#354E41]">
                {status.statusMessage}
              </p>
              <p className="mt-6 text-xs text-[#6B7A71]">
                Zero recipient details are stored or shared here — just a quiet
                spark of kindness.
              </p>
            </div>
          )}

          <div className="mt-7 text-center">
            <Link
              href="/"
              className="inline-block rounded-xl bg-[#193B2C] px-5 py-2.5 text-xs font-semibold text-[#F7F3EA] hover:bg-[#234F3B] transition"
            >
              Return home
            </Link>
          </div>
        </div>
      </div>
    </main>
  );
}
