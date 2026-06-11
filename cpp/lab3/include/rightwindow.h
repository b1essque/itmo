#ifndef RIGHTWINDOW_H
#define RIGHTWINDOW_H

#include "fatmodel.h"

#include <QFile>
#include <QFileInfo>
#include <QMessageBox>
#include <QPushButton>
#include <QTreeView>
#include <QVBoxLayout>
#include <QWidget>

class RightWindow : public QWidget
{
	Q_OBJECT

  public:
	explicit RightWindow(QWidget* parent = nullptr);
	QModelIndexList getSelectedIndexes() const;
	void copyFiles(const QModelIndexList& indexes, const QString& destDir);
	QModelIndex getCurrentIndex() const;

  public slots:
	void openFatFromPath(const QString& filePath);

  private slots:
	void doubleClick(const QModelIndex& index);
	void backButton();

  private:
	QTreeView* m_treeView = nullptr;
	FatModel* m_model = nullptr;
};

#endif	  // RIGHTWINDOW_H
