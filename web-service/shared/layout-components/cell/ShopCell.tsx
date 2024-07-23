import Shop from "@/shared/types/shop.t";
import Link from "next/link";
import React from "react";

interface ShopCellProps {
  shop?: Shop
}

export default function ShopCell({shop}: ShopCellProps) {
  if (!shop) {
    return <span className="text-danger">No Shop</span>
  }
  return (
    <Link aria-label="anchor" href="#!" className="text-primary">
      {shop.name}
    </Link>
  )
}
