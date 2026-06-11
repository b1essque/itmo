#ifndef MAINWINDOW_H
#define MAINWINDOW_H

#include "leftwindow.h"
#include "rightwindow.h"

#include <QApplication>
#include <QFileInfo>
#include <QInputDialog>
#include <QKeyEvent>
#include <QMainWindow>
#include <QMap>
#include <QMessageBox>
#include <QPushButton>
#include <QShortcut>
#include <QSplitter>
#include <QToolBar>
#include <QTreeView>
#include <QVBoxLayout>
#include <QWidget>

class MainWindow : public QMainWindow
{
	Q_OBJECT

  public:
	MainWindow(QWidget* parent = nullptr, const QString& initialPath = "");
	~MainWindow();

  private:
	bool isDarkTheme = false;
	void applyDarkTheme(bool enable);

  private slots:
	void changeTheme();
};
#endif	  // MAINWINDOW_H
