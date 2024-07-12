import React from "react";
import Link from "next/link";

interface PaginationProps {
  total: number;
  currentPage: number;
  pageSize: number;
}

export default function Pagination({}: PaginationProps) {
  return (
    <div className="flex items-center flex-wrap overflow-auto">
      <div className="mb-2 sm:mb-0">
        Showing <b>1</b> to <b>10</b> of <b>10</b> entries <i
        className="bi bi-arrow-right ms-2 font-semibold"></i>
      </div>
      <div className="ms-auto">
        <nav aria-label="Page navigation">
          <ul className="ti-pagination  mb-0">
            <li className="page-item disabled"><Link
              className="page-link px-3 py-[0.375rem]" href="#!">Previous</Link></li>
            <li className="page-item"><Link
              className="page-link active px-3 py-[0.375rem]" href="#!">1</Link></li>
            <li className="page-item"><Link className="page-link px-3 py-[0.375rem]"
                                            href="#!">2</Link></li>
            <li className="page-item"><Link className="page-link px-3 py-[0.375rem]"
                                            href="#!">3</Link></li>
            <li className="page-item"><Link className="page-link px-3 py-[0.375rem]"
                                            href="#!">4</Link></li>
            <li className="page-item"><Link className="page-link px-3 py-[0.375rem]"
                                            href="#!">5</Link></li>
            <li className="page-item"><Link className="page-link px-3 py-[0.375rem]"
                                            href="#!">Next</Link></li>
          </ul>
        </nav>
      </div>
    </div>
  )
}
