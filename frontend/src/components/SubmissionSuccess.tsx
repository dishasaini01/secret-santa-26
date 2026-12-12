"use client";

import React, { useState } from "react";
import Link from "next/link";
import { SubmitLetterResponse } from "@/lib/api";

interface Props {
  result: SubmitLetterResponse;
}

export function SubmissionSuccess({ result }: Props) {
  const [copied, setCopied] = useState(false);

  const receiptPath = `/receipt/${result.receiptToken}`;
  const fullReceiptUrl =
    typeof window !== "undefined"
      ? `${window.location.origin}${receiptPath}`
      : receiptPath;

  async function copyReceiptLink() {
    try {
      await navigator.clipboard.writeText(fullReceiptUrl);
      setCopied(true);
      setTimeout(() => setCopied(false), 2500);
    } catch {
      setCopied(false);
    }
  }

  return (
    <div className="rounded-[24px] bg-[#F5ECE0] p-7 sm:p-8 text-[#193B2C] shadow-[0_24px_60px_rgba(0,0,0,0.3)]">
      {/* Wax seal / postmark badge */}
      <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-full bg-[#E56B6B]/15 text-[#D25555] border border-[#E56B6B]/30">
        <svg
          className="h-7 w-7"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="1.8"
          strokeLinecap="round"
          strokeLinejoin="round"
        >
          <path d="M4 6h16a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2Z" />
          <path d="m22 8-10 6L2 8" />
        </svg>
      </div>

      <p className="mt-4 text-center text-xs font-semibold uppercase tracking-[0.16em] text-[#5B6E63]">
        You&apos;re in
      </p>

      <h2 className="mt-2 text-center text-2xl font-bold tracking-tight text-[#193B2C]">
        Sealed &amp; tucked away.
      </h2>

      <p className="mt-3 text-center text-[15.5px] leading-relaxed text-[#314A3E]">
        {result.message}
      </p>

      <div className="mt-6 rounded-2xl border border-[#E2D4C0] bg-[#FAF4EB] p-4 text-center">
        <p className="text-xs font-semibold uppercase tracking-wider text-[#627369]">
          Quiet keepsake link (optional)
        </p>
        <p className="mt-1 text-xs leading-relaxed text-[#55665D]">
          Save this anonymous link if you want to check after December 25
          whether your words made someone&apos;s Christmas a little better. No
          identities are ever shown.
        </p>

        <div className="mt-3 flex flex-col sm:flex-row items-center justify-center gap-2">
          <Link
            href={receiptPath}
            className="w-full sm:w-auto rounded-lg border border-[#193B2C]/25 bg-white px-3.5 py-2 text-xs font-semibold text-[#193B2C] hover:bg-[#F2ECE1] transition"
          >
            Open receipt page
          </Link>
          <button
            type="button"
            onClick={copyReceiptLink}
            className="w-full sm:w-auto rounded-lg bg-[#193B2C] px-3.5 py-2 text-xs font-semibold text-[#F7F3EA] hover:bg-[#224F3B] transition cursor-pointer"
          >
            {copied ? "Copied!" : "Copy private link"}
          </button>
        </div>
      </div>

      <p className="mt-5 text-center text-xs text-[#69776F]">
        {result.totalLettersWaiting.toLocaleString()}{" "}
        {result.totalLettersWaiting === 1 ? "letter" : "letters"} now waiting
        for December 25.
      </p>
    </div>
  );
}
