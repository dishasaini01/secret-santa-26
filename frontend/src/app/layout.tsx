import type { Metadata } from "next";
import { Lora, Plus_Jakarta_Sans } from "next/font/google";
import "./globals.css";

const sans = Plus_Jakarta_Sans({
  subsets: ["latin"],
  variable: "--font-sans",
  display: "swap",
});

const serif = Lora({
  subsets: ["latin"],
  variable: "--font-serif",
  display: "swap",
});

export const metadata: Metadata = {
  title: "dear stranger. — A Christmas Project",
  description:
    "Write a letter of kindness to a complete stranger. Receive one from another stranger on December 25.",
  openGraph: {
    title: "dear stranger. — A Christmas Project",
    description:
      "You write a little kindness into the universe. Somewhere, someone receives it on December 25.",
    type: "website",
  },
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en" className={`${sans.variable} ${serif.variable}`}>
      <body className="bg-christmas-forest font-[family-name:var(--font-sans)] antialiased selection:bg-[#E56B6B]/30 selection:text-white">
        {children}
      </body>
    </html>
  );
}
