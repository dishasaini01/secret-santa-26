"use client";

import React, { useEffect, useState } from "react";
import {
  fetchProjectStats,
  ProjectStatsResponse,
  SubmitLetterResponse,
} from "@/lib/api";
import { SnowfallBackground } from "@/components/SnowfallBackground";
import { EnvelopeIllustration } from "@/components/EnvelopeIllustration";
import { ChristmasCountdown } from "@/components/ChristmasCountdown";
import { LetterComposer } from "@/components/LetterComposer";
import { SubmissionSuccess } from "@/components/SubmissionSuccess";
import { HowItWorks } from "@/components/HowItWorks";

export default function HomePage() {
  const [stats, setStats] = useState<ProjectStatsResponse | null>(null);
  const [submitted, setSubmitted] = useState<SubmitLetterResponse | null>(null);

  useEffect(() => {
    let active = true;
    fetchProjectStats()
      .then((data) => {
        if (active) setStats(data);
      })
      .catch(() => {
        // Gracefully render even before backend stats respond
      });
    return () => {
      active = false;
    };
  }, []);

  function handleSuccess(response: SubmitLetterResponse) {
    setSubmitted(response);
    setStats((prev) =>
      prev
        ? { ...prev, totalLetters: response.totalLettersWaiting }
        : {
            totalLetters: response.totalLettersWaiting,
            totalReactions: 0,
            submissionsOpen: true,
            submissionsCloseAt: "2026-12-24T23:59:59Z",
            deliveryDate: response.deliveryDate,
            retentionDeleteAt: response.retentionDeleteAt,
          }
    );
  }

  return (
    <main className="relative min-h-screen overflow-x-hidden">
      <SnowfallBackground />

      <div className="relative z-10 mx-auto max-w-[540px] px-5 pt-7 sm:pt-9">
        {/* Top bar matching mockup */}
        <header className="flex items-center justify-between">
          <span className="text-[22px] font-bold tracking-tight text-[#F7F3EA]">
            dear stranger.
          </span>
          <span className="text-[11px] font-medium uppercase tracking-[0.14em] text-[#D2E1D7]">
            A CHRISTMAS PROJECT <span aria-hidden="true">✳</span>
          </span>
        </header>

        {/* Envelope illustration */}
        <div className="mx-auto mt-6 max-w-[340px] sm:max-w-[360px]">
          <EnvelopeIllustration />
        </div>

        {/* Hero headline & subtitle */}
        <section className="mt-5 text-left sm:text-center">
          <h1 className="text-[31px] sm:text-[36px] font-bold leading-[1.15] tracking-tight text-[#F9F6EE]">
            A letter for someone you&apos;ve never met.
          </h1>
          <p className="mt-3 text-[15.5px] leading-relaxed text-[#D0E0D6]">
            This Christmas, let&apos;s remind each other that the world is a
            little kinder than we think.
          </p>
        </section>

        {/* Countdown + Kindness Counter */}
        <div className="mt-5">
          <ChristmasCountdown stats={stats} />
        </div>

        {/* Main Step 1 / Step 2 Card */}
        <section className="mt-6">
          {submitted ? (
            <SubmissionSuccess result={submitted} />
          ) : (
            <LetterComposer
              submissionsOpen={stats?.submissionsOpen ?? true}
              onSuccess={handleSuccess}
            />
          )}
        </section>

        {/* Footer line directly beneath the card matching mockup */}
        <p className="mt-4 text-center text-[13.5px] text-[#C8D9CE]">
          Your letter will reach a stranger on December 25.
        </p>
      </div>

      <div className="relative z-10">
        <HowItWorks />
      </div>
    </main>
  );
}
