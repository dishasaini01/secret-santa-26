import React from "react";
import Link from "next/link";
import { SnowfallBackground } from "@/components/SnowfallBackground";

const COMMITMENTS = [
  {
    title: "Complete Anonymity",
    body: "Sender and recipient identities are never exposed in emails, API responses, or on the website. Letters contain only the words you chose to share.",
  },
  {
    title: "One Letter Per Email",
    body: "We store a salted cryptographic hash of your normalized email to prevent duplicate entries and keep the exchange fair for everyone.",
  },
  {
    title: "Kindness & Safety Filtering",
    body: "Before a letter enters the exchange, automated checks filter out links, phone numbers, embedded email addresses, spam, and abusive or harmful language.",
  },
  {
    title: "Fair Random Matching (Never Your Own)",
    body: "After submissions close, letters are paired using Sattolo's single-cycle derangement algorithm — mathematically guaranteeing nobody receives their own letter. If fewer than two people participate, a curated community kindness note is sent instead.",
  },
  {
    title: "Automatic Data Deletion",
    body: "All email addresses, letters, optional notes to self, and delivery records are permanently deleted after January 15.",
  },
  {
    title: "Community Project Notice",
    body: "dear stranger. is a volunteer-built experiment in human kindness, not a guaranteed personal advice, therapy, or crisis support service.",
  },
];

export default function PrivacyPage() {
  return (
    <main className="relative min-h-screen">
      <SnowfallBackground />
      <div className="relative z-10 mx-auto max-w-2xl px-5 py-10 sm:py-14">
        <header className="mb-8 flex items-center justify-between">
          <Link
            href="/"
            className="text-xl font-bold tracking-tight text-[#F7F3EA]"
          >
            dear stranger.
          </Link>
          <Link
            href="/"
            className="text-xs font-medium text-[#D2E1D7] hover:text-white underline underline-offset-4"
          >
            Write a letter
          </Link>
        </header>

        <div className="rounded-[24px] bg-[#F5ECE0] p-7 sm:p-10 text-[#193B2C] shadow-[0_24px_60px_rgba(0,0,0,0.3)]">
          <p className="text-xs font-semibold uppercase tracking-[0.16em] text-[#5B6E63]">
            Trust &amp; Care
          </p>
          <h1 className="mt-2 text-2xl sm:text-3xl font-bold tracking-tight">
            Privacy, Moderation &amp; Safety
          </h1>
          <p className="mt-3 text-sm leading-relaxed text-[#48594F]">
            Because people share heartfelt words and personal email addresses
            here, protecting both is at the center of how this site works.
          </p>

          <div className="mt-7 space-y-5">
            {COMMITMENTS.map((item) => (
              <div
                key={item.title}
                className="rounded-2xl border border-[#E6DAC8] bg-white/80 p-4 sm:p-5"
              >
                <h2 className="text-base font-bold text-[#193B2C]">
                  {item.title}
                </h2>
                <p className="mt-1.5 text-sm leading-relaxed text-[#42554A]">
                  {item.body}
                </p>
              </div>
            ))}
          </div>

          <div className="mt-8 text-center">
            <Link
              href="/"
              className="inline-block rounded-xl bg-[#193B2C] px-6 py-3 text-sm font-semibold text-[#F7F3EA] hover:bg-[#234F3B] transition"
            >
              Back to the mailbox
            </Link>
          </div>
        </div>
      </div>
    </main>
  );
}
