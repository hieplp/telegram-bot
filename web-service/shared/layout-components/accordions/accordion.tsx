import React from "react";
import ChevronDown from "@/public/assets/iconfonts/tabler-icons/icons-react/icons-js/chevron-down";
import ChevronUp from "@/public/assets/iconfonts/tabler-icons/icons-react/icons-js/chevron-up";

interface AccordionProps {
  title: string;
  children: React.ReactNode;
  isLast?: boolean;
}

export default function Accordion({
                                    title,
                                    children,
                                    isLast
                                  }: AccordionProps) {
  // Generate id for the accordion
  const id = Math.random().toString(36).substring(7);
  return (
    <div
      className={`hs-accordion accordion-item overflow-hidden ${isLast ? "" : "border-b border-gray-200 dark:border-gray-700"}`}
    >
      <button
        className="hs-accordion-toggle accordion-button hs-accordion-active:text-primary hs-accordion-active:pb-3 group py-0 inline-flex items-center gap-x-3 w-full font-semibold text-start text-gray-800 transition hover:text-gray-500 dark:hs-accordion-active:text-primary dark:text-gray-200 dark:hover:text-white/80"
        aria-controls={id}
        type="button"
      >

        <ChevronDown
          className="hs-accordion-active:hidden hs-accordion-active:text-primary hs-accordion-active:group-hover:text-primary block w-3 h-3 text-gray-600 group-hover:text-gray-500 dark:text-[#8c9097] dark:text-white/50"/>
        <ChevronUp
          className="hs-accordion-active:block hs-accordion-active:text-primary hs-accordion-active:group-hover:text-primary hidden w-3 h-3 text-gray-600 group-hover:text-gray-500 dark:text-[#8c9097] dark:text-white/50"/>

        {title}
      </button>
      <div
        id={id}
        className="hs-accordion-content w-full hidden overflow-hidden transition-[height] duration-300"
        aria-labelledby="hs-basic-with-arrow-heading-one"
      >
        <div className="accordion-body">
          {children}
        </div>
      </div>
    </div>
  )
}
