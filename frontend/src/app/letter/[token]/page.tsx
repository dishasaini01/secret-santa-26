"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import {
  ApiClientError,
  fetchReceivedLetter,
  ReceivedLetterResponse,
} from "@/lib/api";
import { SnowfallBackground } from "@/components/SnowfallBackground";
import { LetterStationery } from "@/components/LetterStationery";

export default function LetterPage() {
  const params = useParams<{ token: string }>();
  const token = params?.token ?? "";

  const [letter, setLetter] = useState<ReceivedLetterResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!token) return;
    let active = true;
    fetchReceivedLetter(token)
      .then((data) => {
        if (active) setLetter(data);
      })
      .catch((err) => {
        if (!active) return;
        if (err instanceof ApiClientError) {
          setError(err.message);
        } else {
          setError("We couldn't open this letter right now.");
        }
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
      <div className="relative z-10">
        {loading ? (
          <div className="mx-auto max-w-md px-6 py-24 text-center text-[#D5E4DA]">
            <p className="text-sm tracking-wide">Opening your envelope...</p>
          </div>
        ) : error || !letter ? (
          <div className="mx-auto max-w-md px-5 py-20 text-center">
            <div className="rounded-[24px] bg-[#F5ECE0] p-8 text-[#193B2C] shadow-xl">
              <h1 className="text-xl font-bold">This letter isn&apos;t here</h1>
              <p className="mt-2.5 text-sm leading-relaxed text-[#4C5C53]">
                {error ||
                  "The link may be incomplete, or the seasonal retention period has passed."}
              </p>
              <Link
                href="/"
                className="mt-6 inline-block rounded-xl bg-[#193B2C] px-5 py-2.5 text-sm font-semibold text-[#F7F3EA] hover:bg-[#234F3B]"
              >
                Back to dear stranger.
              </Link>
            </div>
          </div>
        ) : (
          <LetterStationery token={token} initialLetter={letter} />
        )}
      </div>
    </main>
  );
}
