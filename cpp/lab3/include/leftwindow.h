#ifndef LEFTWINDOW_H
#define LEFTWINDOW_H

#include <QDebug>
#include <QDir>
#include <QFileDialog>
#include <QFileSystemModel>
#include <QInputDialog>
#include <QLabel>
#include <QLineEdit>
#include <QMessageBox>
#include <QPushButton>
#include <QTreeView>
#include <QVBoxLayout>
#include <QVariant>
#include <QWidget>

class LeftWindow : public QWidget
{
	Q_OBJECT

  public:
	explicit LeftWindow(QWidget* parent = nullptr);
	QString getCurrentPath() const;
	void processImageMount(const QString& filePath);

  signals:
	void fatFileSelected(const QString& path);

  private slots:
	friend class MainWindow;
	void processMount();
	void deleteSelectedItems();
	void calculateDirectorySizes();
	void createDirectory();

  private:
	QTreeView* m_treeView = nullptr;
	QFileSystemModel* m_model = nullptr;
	QLineEdit* m_pathEdit = nullptr;

	void copyFiles(const QVariant& files);
	void openAndSelectFile(const QString& filePath);
};

#endif	  // LEFTWINDOW_H
