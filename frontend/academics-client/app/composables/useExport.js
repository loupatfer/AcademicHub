/**
 * Composable for exporting data in various formats (CSV, PDF, JSON)
 */
export function useExport() {
  /**
   * Export data as CSV
   * @param {string} filename - Filename without extension
   * @param {string} csvContent - CSV content string
   */
  function exportCSV(filename, csvContent) {
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' })
    downloadBlob(blob, `${filename}.csv`)
  }

  /**
   * Export data as JSON
   * @param {string} filename - Filename without extension
   * @param {object} data - Data to export
   */
  function exportJSON(filename, data) {
    const jsonContent = JSON.stringify(data, null, 2)
    const blob = new Blob([jsonContent], { type: 'application/json' })
    downloadBlob(blob, `${filename}.json`)
  }

  /**
   * Export data as PDF using jsPDF
   * @param {string} filename - Filename without extension
   * @param {object} data - Statistics data object
   */
  async function exportPDF(filename, data) {
    // Dynamically import jsPDF to avoid SSR issues
    const { default: jsPDF } = await import('jspdf')
    const { default: autoTable } = await import('jspdf-autotable')

    const doc = new jsPDF()
    const pageWidth = doc.internal.pageSize.getWidth()
    
    // Title
    doc.setFontSize(20)
    doc.setFont('helvetica', 'bold')
    doc.text('Platform Statistics Report', pageWidth / 2, 20, { align: 'center' })
    
    // Date
    doc.setFontSize(10)
    doc.setFont('helvetica', 'normal')
    doc.text(`Generated: ${new Date().toLocaleString()}`, pageWidth / 2, 28, { align: 'center' })
    
    let yPosition = 40

    // Overview Section
    if (data.overview) {
      doc.setFontSize(14)
      doc.setFont('helvetica', 'bold')
      doc.text('Overview', 14, yPosition)
      yPosition += 8

      const overviewData = [
        ['Total Users', data.overview.totalUsers],
        ['Active Users', data.overview.activeUsers],
        ['Total Publications', data.overview.totalPublications],
        ['Total Ratings', data.overview.totalRatings],
        ['Total Comments', data.overview.totalComments],
        ['Average Rating', data.overview.averageRating?.toFixed(2) || 'N/A'],
        ['Total Tags', data.overview.totalTags],
      ]

      autoTable(doc, {
        startY: yPosition,
        head: [['Metric', 'Value']],
        body: overviewData,
        theme: 'grid',
        headStyles: { fillColor: [180, 83, 9] }, // rust-600
        styles: { fontSize: 10, font: 'helvetica' },
      })

      yPosition = doc.lastAutoTable.finalY + 15
    }

    // Users by Role Section
    if (data.overview?.usersByRole) {
      doc.setFontSize(14)
      doc.setFont('helvetica', 'bold')
      doc.text('Users by Role', 14, yPosition)
      yPosition += 8

      const roleData = Object.entries(data.overview.usersByRole).map(([role, count]) => [role, count])

      autoTable(doc, {
        startY: yPosition,
        head: [['Role', 'Count']],
        body: roleData,
        theme: 'grid',
        headStyles: { fillColor: [180, 83, 9] },
        styles: { fontSize: 10 },
      })

      yPosition = doc.lastAutoTable.finalY + 15
    }

    // Rating Distribution Section
    if (data.distributions?.ratingDistribution) {
      // Check if we need a new page
      if (yPosition > 220) {
        doc.addPage()
        yPosition = 20
      }

      doc.setFontSize(14)
      doc.setFont('helvetica', 'bold')
      doc.text('Rating Distribution', 14, yPosition)
      yPosition += 8

      const ratingData = Object.entries(data.distributions.ratingDistribution)
        .map(([stars, count]) => [`${stars} Stars`, count])

      autoTable(doc, {
        startY: yPosition,
        head: [['Rating', 'Count']],
        body: ratingData,
        theme: 'grid',
        headStyles: { fillColor: [180, 83, 9] },
        styles: { fontSize: 10 },
      })

      yPosition = doc.lastAutoTable.finalY + 15
    }

    // Publications by Area Section
    if (data.distributions?.publicationsByArea) {
      // Check if we need a new page
      if (yPosition > 220) {
        doc.addPage()
        yPosition = 20
      }

      doc.setFontSize(14)
      doc.setFont('helvetica', 'bold')
      doc.text('Publications by Scientific Area', 14, yPosition)
      yPosition += 8

      const areaData = Object.entries(data.distributions.publicationsByArea)
        .filter(([_, count]) => count > 0)
        .map(([area, count]) => [area, count])

      autoTable(doc, {
        startY: yPosition,
        head: [['Scientific Area', 'Publications']],
        body: areaData,
        theme: 'grid',
        headStyles: { fillColor: [180, 83, 9] },
        styles: { fontSize: 10 },
      })

      yPosition = doc.lastAutoTable.finalY + 15
    }

    // Leaderboards Section
    if (data.leaderboards?.topPublications?.length > 0) {
      // Check if we need a new page
      if (yPosition > 180) {
        doc.addPage()
        yPosition = 20
      }

      doc.setFontSize(14)
      doc.setFont('helvetica', 'bold')
      doc.text('Top Rated Publications', 14, yPosition)
      yPosition += 8

      const pubData = data.leaderboards.topPublications.map((pub, i) => [
        i + 1,
        pub.title?.substring(0, 40) || 'Untitled',
        pub.averageRating?.toFixed(1) || 'N/A',
        pub.ratingCount || 0,
      ])

      autoTable(doc, {
        startY: yPosition,
        head: [['#', 'Title', 'Avg Rating', 'Ratings']],
        body: pubData,
        theme: 'grid',
        headStyles: { fillColor: [180, 83, 9] },
        styles: { fontSize: 9 },
        columnStyles: { 1: { cellWidth: 80 } },
      })
    }

    // Footer
    const pageCount = doc.internal.getNumberOfPages()
    for (let i = 1; i <= pageCount; i++) {
      doc.setPage(i)
      doc.setFontSize(8)
      doc.setFont('helvetica', 'normal')
      doc.text(
        `Page ${i} of ${pageCount}`,
        pageWidth / 2,
        doc.internal.pageSize.getHeight() - 10,
        { align: 'center' }
      )
    }

    doc.save(`${filename}.pdf`)
  }

  /**
   * Helper function to download a blob
   */
  function downloadBlob(blob, filename) {
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = filename
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
  }

  /**
   * Convert statistics object to CSV string
   */
  function statsToCSV(stats) {
    const lines = ['Metric,Value']
    
    if (stats.overview) {
      lines.push(`Total Users,${stats.overview.totalUsers}`)
      lines.push(`Active Users,${stats.overview.activeUsers}`)
      lines.push(`Inactive Users,${stats.overview.inactiveUsers}`)
      lines.push(`Total Publications,${stats.overview.totalPublications}`)
      lines.push(`Visible Publications,${stats.overview.visiblePublications}`)
      lines.push(`Hidden Publications,${stats.overview.hiddenPublications}`)
      lines.push(`Average Rating,${stats.overview.averageRating?.toFixed(2) || 0}`)
      lines.push(`Total Ratings,${stats.overview.totalRatings}`)
      lines.push(`Total Comments,${stats.overview.totalComments}`)
      lines.push(`Total Tags,${stats.overview.totalTags}`)
      
      lines.push('')
      lines.push('Users by Role')
      for (const [role, count] of Object.entries(stats.overview.usersByRole || {})) {
        lines.push(`${role},${count}`)
      }
    }

    if (stats.distributions?.ratingDistribution) {
      lines.push('')
      lines.push('Rating Distribution')
      for (const [rating, count] of Object.entries(stats.distributions.ratingDistribution)) {
        lines.push(`${rating} Stars,${count}`)
      }
    }

    if (stats.distributions?.publicationsByArea) {
      lines.push('')
      lines.push('Publications by Scientific Area')
      for (const [area, count] of Object.entries(stats.distributions.publicationsByArea)) {
        lines.push(`${area},${count}`)
      }
    }

    return lines.join('\n')
  }

  return {
    exportCSV,
    exportJSON,
    exportPDF,
    statsToCSV,
  }
}
