import React, {useMemo} from "react";
import Link from "next/link";
import ArrowLeftIcon from "@/shared/layout-components/icon/ArrowLeftIcon";
import ArrowRightIcon from "@/shared/layout-components/icon/ArrowRightIcon";

interface PaginationTypeProps {
  children: React.ReactNode
  isActive?: boolean
  disabled?: boolean
  onClick?: () => void
}

const PaginationItem = ({
                          children,
                          isActive,
                          disabled,
                          onClick
                        }: PaginationTypeProps) => {
  const clazz = useMemo(() => {
    let c = 'page-item'

    if (disabled) {
      c += ' disabled'
    }

    return c;
  }, [disabled, isActive])

  return (
    <li
      className={clazz}
      onClick={disabled ? undefined : onClick}
    >
      <Link
        className={"page-link " + (isActive ? 'active' : "")}
        href="#"
      >
        {children}
      </Link>
    </li>
  )
}

interface PaginationProps {
  total: number;
  currentPage: number;
  pageSize: number;
  setCurrentPage: (page: number) => void
}

export default function Pagination({
                                     total,
                                     currentPage,
                                     pageSize,
                                     setCurrentPage
                                   }: PaginationProps) {

  const totalPages = useMemo(() => {
    return Math.ceil(total / pageSize)
  }, [total, pageSize])

  const isActive = (page: number) => {
    return currentPage === page
  }

  const handlePrev = () => {
    if (currentPage === 1) return
    setCurrentPage(currentPage - 1)
  }

  const handleNext = () => {
    if (currentPage >= totalPages) return
    setCurrentPage(currentPage + 1)
  }

  if (totalPages === 0) {
    return (
      <div className="text-center ">
        List is empty
      </div>
    )
  }

  if (totalPages === 1) {
    return (
      <div className="float-left">
        Showing <b>1</b> to <b>{total}</b> of <b>{total}</b> entries
      </div>
    )
  }

  return (
    <div className="flex items-center flex-wrap overflow-auto pt-3">
      <div className="">
        Showing <b>{(currentPage - 1) * pageSize + 1}</b> to <b>{(currentPage) * pageSize}</b> of <b>{total}</b> entries
      </div>

      <div className="ms-auto">
        <nav aria-label="Page navigation" className="pagination-style-1">
          <ul className="ti-pagination mb-0 space-x-1">

            {/* Previous Button */}
            <PaginationItem
              disabled={currentPage === 1}
              onClick={handlePrev}
            >
              <ArrowLeftIcon/>
            </PaginationItem>

            {/* First */}
            <PaginationItem
              isActive={isActive(1)}
              onClick={() => setCurrentPage(1)}
            >
              1
            </PaginationItem>

            {/* Second */}
            {(currentPage <= 2 || currentPage > (totalPages - 2)) && (
              <PaginationItem
                isActive={isActive(2)}
                onClick={() => setCurrentPage(2)}
              >
                2
              </PaginationItem>
            )}

            {(currentPage >= 3 && currentPage <= (totalPages - 2)) && (
              <>

                <PaginationItem disabled>
                  ...
                </PaginationItem>


                <PaginationItem
                  onClick={() => setCurrentPage(currentPage - 1)}
                >
                  {currentPage - 1}
                </PaginationItem>

                <PaginationItem
                  isActive
                  onClick={() => setCurrentPage(currentPage)}
                >
                  {currentPage}
                </PaginationItem>

                <PaginationItem
                  onClick={() => setCurrentPage(currentPage + 1)}
                >
                  {currentPage + 1}
                </PaginationItem>
              </>
            )}

            {totalPages > 4 && (
              <PaginationItem
                onClick={() => {
                }}>
                ...
              </PaginationItem>
            )}

            {((currentPage < 3 || currentPage > (totalPages - 2)) && totalPages > 3) && (
              <PaginationItem
                isActive={isActive(totalPages - 1)}
                onClick={() => setCurrentPage(totalPages - 1)}
              >
                {totalPages - 1}
              </PaginationItem>
            )}

            {(totalPages > 2) && (
              <PaginationItem
                isActive={isActive(totalPages)}
                onClick={() => setCurrentPage(totalPages)}
              >
                {totalPages}
              </PaginationItem>
            )}

            <PaginationItem
              disabled={currentPage === totalPages}
              onClick={handleNext}
            >
              <ArrowRightIcon/>
            </PaginationItem>

          </ul>
        </nav>
      </div>

    </div>
  )
}
