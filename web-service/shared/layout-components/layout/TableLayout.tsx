interface TableLayoutProps {
  children: React.ReactNode
}

export default function TableLayout({children}: TableLayoutProps) {
  return (
    <div className="table-responsive">
      <table className="table table-hover whitespace-nowrap min-w-full">
        {children}
      </table>
    </div>
  )
}
